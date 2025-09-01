package com.emp.GesEmp.services;

import com.emp.GesEmp.entities.Departement;
import com.emp.GesEmp.repositories.DepartementRepository;
import com.emp.GesEmp.repositories.EmployeRepository;
import com.emp.GesEmp.dtos.DepartementDto;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class DepartementService {

    @Autowired
    private DepartementRepository departementRepository;

    @Autowired
    private EmployeRepository employeRepository;

    private DepartementDto toDTO(Departement departement) {
        DepartementDto dto = new DepartementDto();
        dto.setId(departement.getId());
        dto.setNomDepartement(departement.getNomDepartement());
        dto.setTailleMax(departement.getTailleMax());
        return dto;
    }

    private Departement toEntity(DepartementDto dto) {
        Departement departement = new Departement();
        departement.setId(dto.getId());
        departement.setNomDepartement(dto.getNomDepartement());
        departement.setTailleMax(dto.getTailleMax());
        return departement;
    }

    public int getTailleActuelle(Long departementId) {
        return Math.toIntExact(employeRepository.countByDepartementId(departementId));
    }

    public List<DepartementDto> getAllDepartements() {
        return departementRepository.findAll().stream().map(this::toDTO).collect(Collectors.toList());
    }

    public Page<DepartementDto> getAllDepartements(Pageable pageable) {
        return departementRepository.findAll(pageable).map(this::toDTO);
    }

    public DepartementDto getDepartementById(Long id) {
        return departementRepository.findById(id).map(this::toDTO).orElse(null);
    }

    public DepartementDto createDepartement(DepartementDto dto) {
        Departement saved = departementRepository.save(toEntity(dto));
        return toDTO(saved);
    }

    public DepartementDto updateDepartement(Long id, DepartementDto dto) {
        return departementRepository.findById(id).map(existing -> {
            existing.setNomDepartement(dto.getNomDepartement());
            existing.setTailleMax(dto.getTailleMax());
            return toDTO(departementRepository.save(existing));
        }).orElse(null);
    }

    public boolean deleteDepartement(Long id) {
        if (!departementRepository.existsById(id)) return false;
        departementRepository.deleteById(id);
        return true;
    }
}

