package com.emp.GesEmp.services;

import com.emp.GesEmp.entities.Employe;
import com.emp.GesEmp.entities.Departement;
import com.emp.GesEmp.entities.Grade;
import com.emp.GesEmp.repositories.DepartementRepository;
import com.emp.GesEmp.repositories.EmployeRepository;
import com.emp.GesEmp.repositories.GradeRepository;
import com.emp.GesEmp.dtos.EmployeDto;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class EmployeService {

    @Autowired
    private EmployeRepository employeRepository;

    @Autowired
    private GradeRepository gradeRepository;

    @Autowired
    private DepartementRepository departementRepository;

    private EmployeDto toDTO(Employe e) {
        EmployeDto dto = new EmployeDto();
        dto.setId(e.getId());
        dto.setNom(e.getNom());
        dto.setPrenom(e.getPrenom());
        dto.setMatricule(e.getMatricule());
        dto.setTel(e.getTel());
        dto.setMail(e.getMail());
        dto.setDateEmbauche(e.getDateEmbauche());
        if (e.getGrade() != null) dto.setGradeId(e.getGrade().getId());
        if (e.getDepartement() != null) dto.setDepartementId(e.getDepartement().getId());
        return dto;
    }

    private Employe toEntity(EmployeDto dto) {
        Employe e = new Employe();
        e.setId(dto.getId());
        e.setNom(dto.getNom());
        e.setPrenom(dto.getPrenom());
        e.setTel(dto.getTel());
        e.setMail(dto.getMail());

        // Grade et Departement
        if (dto.getGradeId() != null) e.setGrade(gradeRepository.findById(dto.getGradeId()).orElse(null));
        if (dto.getDepartementId() != null) e.setDepartement(departementRepository.findById(dto.getDepartementId()).orElse(null));

        return e;
    }

    // Méthode pour générer matricule automatique
    private String generateMatricule() {
        String lastMatricule = employeRepository.findTopByOrderByIdDesc()
                .map(Employe::getMatricule)
                .orElse("EMP-000");
        int num = Integer.parseInt(lastMatricule.split("-")[1]) + 1;
        return String.format("EMP-%03d", num);
    }

    public List<EmployeDto> getAllEmployes() {
        return employeRepository.findAll().stream().map(this::toDTO).collect(Collectors.toList());
    }
    public List<EmployeDto> searchEmployes(String searchTerm) {
        if (searchTerm == null || searchTerm.trim().isEmpty()) {
            return getAllEmployes();
        }

        List<Employe> employes = employeRepository.searchByNomPrenomOrMatricule(searchTerm.trim());
        return employes.stream().map(this::toDTO).collect(Collectors.toList());
    }
    public Page<EmployeDto> getAllEmployes(Pageable pageable) {
        return employeRepository.findAll(pageable).map(this::toDTO);
    }

    public EmployeDto getEmployeById(Long id) {
        return employeRepository.findById(id).map(this::toDTO).orElse(null);
    }

    public EmployeDto createEmploye(EmployeDto dto) {
        // Validation de l'email unique
        if (dto.getMail() != null && employeRepository.findByMail(dto.getMail()).isPresent()) {
            throw new RuntimeException("Un employé avec cet email existe déjà");
        }

        // Validation du département (si spécifié)
        if (dto.getDepartementId() != null) {
            Departement departement = departementRepository.findById(dto.getDepartementId())
                    .orElseThrow(() -> new RuntimeException("Département non trouvé"));

            // Vérifier si le département n'est pas plein
            int tailleActuelle = Math.toIntExact(employeRepository.countByDepartementId(dto.getDepartementId()));
            if (tailleActuelle >= departement.getTailleMax()) {
                throw new RuntimeException("Le département '" + departement.getNomDepartement() + "' est plein (max: " + departement.getTailleMax() + ")");
            }
        }

        // Validation du grade (si spécifié)
        if (dto.getGradeId() != null && !gradeRepository.existsById(dto.getGradeId())) {
            throw new RuntimeException("Grade non trouvé");
        }

        // Création de l'entité
        Employe e = toEntity(dto);
        e.setMatricule(generateMatricule());        // Matricule automatique
        e.setDateEmbauche(LocalDate.now());         // Date embauche = aujourd'hui

        Employe saved = employeRepository.save(e);
        return toDTO(saved);
    }
    public EmployeDto updateEmploye(Long id, EmployeDto dto) {
        return employeRepository.findById(id).map(existing -> {
            existing.setNom(dto.getNom());
            existing.setPrenom(dto.getPrenom());
            existing.setTel(dto.getTel());
            existing.setMail(dto.getMail());
            if (dto.getGradeId() != null) existing.setGrade(gradeRepository.findById(dto.getGradeId()).orElse(null));
            if (dto.getDepartementId() != null) existing.setDepartement(departementRepository.findById(dto.getDepartementId()).orElse(null));
            return toDTO(employeRepository.save(existing));
        }).orElse(null);
    }

    public boolean deleteEmploye(Long id) {
        if (!employeRepository.existsById(id)) return false;
        employeRepository.deleteById(id);
        return true;
    }
}
