package com.emp.GesEmp.services;

import com.emp.GesEmp.dtos.MissionDto;
import com.emp.GesEmp.entities.Mission;
import com.emp.GesEmp.repositories.EmployeRepository;
import com.emp.GesEmp.repositories.MissionRepository;
import com.emp.GesEmp.entities.Employe;
import com.emp.GesEmp.entities.StatutMission;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class MissionService {

    @Autowired
    private MissionRepository missionRepository;

    @Autowired
    private EmployeRepository employeRepository;

    // Formateur de date pour la conversion
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ISO_LOCAL_DATE;

    private MissionDto toDTO(Mission m) {
        MissionDto dto = new MissionDto();
        dto.setId(m.getId());
        dto.setDescription(m.getDescription());
        dto.setLieu(m.getLieu());

        // Conversion LocalDate → String
        dto.setDateDebut(m.getDateDebut() != null ? m.getDateDebut().format(DATE_FORMATTER) : null);
        dto.setDateFin(m.getDateFin() != null ? m.getDateFin().format(DATE_FORMATTER) : null);

        dto.setStatut(m.getStatut().name());
        if (m.getEmploye() != null) dto.setEmployeId(m.getEmploye().getId());
        return dto;
    }

    private Mission toEntity(MissionDto dto) {
        Mission m = new Mission();
        m.setId(dto.getId());
        m.setDescription(dto.getDescription());
        m.setLieu(dto.getLieu());

        // Conversion String → LocalDate avec validation
        if (dto.getDateDebut() != null && !dto.getDateDebut().isEmpty()) {
            try {
                m.setDateDebut(LocalDate.parse(dto.getDateDebut(), DATE_FORMATTER));
            } catch (Exception e) {
                throw new IllegalArgumentException("Format de date début invalide: " + dto.getDateDebut());
            }
        }

        if (dto.getDateFin() != null && !dto.getDateFin().isEmpty()) {
            try {
                m.setDateFin(LocalDate.parse(dto.getDateFin(), DATE_FORMATTER));
            } catch (Exception e) {
                throw new IllegalArgumentException("Format de date fin invalide: " + dto.getDateFin());
            }
        }

        // Gestion du statut avec valeur par défaut
        if (dto.getStatut() != null && !dto.getStatut().isEmpty()) {
            try {
                m.setStatut(StatutMission.valueOf(dto.getStatut()));
            } catch (IllegalArgumentException e) {
                m.setStatut(StatutMission.EN_ATTENTE);
            }
        } else {
            m.setStatut(StatutMission.EN_ATTENTE);
        }

        if (dto.getEmployeId() != null) {
            Employe e = employeRepository.findById(dto.getEmployeId()).orElse(null);
            m.setEmploye(e);
        }
        return m;
    }

    public List<MissionDto> getAllMissions() {
        return missionRepository.findAll().stream().map(this::toDTO).collect(Collectors.toList());
    }

    public Page<MissionDto> getMissionsPage(Pageable pageable) {
        return missionRepository.findAll(pageable).map(this::toDTO);
    }

    public MissionDto getMissionById(Long id) {
        return missionRepository.findById(id).map(this::toDTO).orElse(null);
    }

    public MissionDto createMission(MissionDto dto) {
        try {
            Mission saved = missionRepository.save(toEntity(dto));
            return toDTO(saved);
        } catch (IllegalArgumentException e) {
            throw new RuntimeException("Erreur de validation: " + e.getMessage());
        }
    }

    public MissionDto updateMission(Long id, MissionDto dto) {
        return missionRepository.findById(id).map(existing -> {
            existing.setDescription(dto.getDescription());
            existing.setLieu(dto.getLieu());

            // Conversion et mise à jour des dates
            if (dto.getDateDebut() != null && !dto.getDateDebut().isEmpty()) {
                try {
                    existing.setDateDebut(LocalDate.parse(dto.getDateDebut(), DATE_FORMATTER));
                } catch (Exception e) {
                    throw new IllegalArgumentException("Format de date début invalide: " + dto.getDateDebut());
                }
            }

            if (dto.getDateFin() != null && !dto.getDateFin().isEmpty()) {
                try {
                    existing.setDateFin(LocalDate.parse(dto.getDateFin(), DATE_FORMATTER));
                } catch (Exception e) {
                    throw new IllegalArgumentException("Format de date fin invalide: " + dto.getDateFin());
                }
            }

            // Mise à jour du statut
            if (dto.getStatut() != null && !dto.getStatut().isEmpty()) {
                try {
                    existing.setStatut(StatutMission.valueOf(dto.getStatut()));
                } catch (IllegalArgumentException e) {
                    // Garder l'ancien statut si le nouveau est invalide
                }
            }

            // Mise à jour de l'employé
            if (dto.getEmployeId() != null) {
                Employe e = employeRepository.findById(dto.getEmployeId()).orElse(null);
                existing.setEmploye(e);
            } else {
                existing.setEmploye(null);
            }

            return toDTO(missionRepository.save(existing));
        }).orElse(null);
    }

    public boolean deleteMission(Long id) {
        if (!missionRepository.existsById(id)) return false;
        missionRepository.deleteById(id);
        return true;
    }

    // Méthode pour récupérer les missions par statut
    public Page<MissionDto> getMissionsByStatut(StatutMission statut, Pageable pageable) {
        Page<Mission> missions = missionRepository.findByStatut(statut, pageable);
        return missions.map(this::toDTO);
    }

    // Méthode pour récupérer toutes les missions filtrées par statut
    public List<MissionDto> getMissionsByStatut(StatutMission statut) {
        List<Mission> missions = missionRepository.findAll().stream()
                .filter(mission -> mission.getStatut() == statut)
                .collect(Collectors.toList());
        return missions.stream().map(this::toDTO).collect(Collectors.toList());
    }

    // Méthode pour récupérer tous les statuts disponibles
    public List<String> getAllStatuts() {
        return Arrays.stream(StatutMission.values())
                .map(Enum::name)
                .collect(Collectors.toList());
    }
}