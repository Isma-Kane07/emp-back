package com.emp.GesEmp.services;

import com.emp.GesEmp.dtos.GradeDto;
import com.emp.GesEmp.entities.Grade;
import com.emp.GesEmp.repositories.GradeRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class GradeService {

    @Autowired
    private GradeRepository gradeRepository;

    private GradeDto toDTO(Grade grade) {
        return new GradeDto(grade.getId(), grade.getLibelle(), grade.isCanManageTeam(), grade.isHasManager());
    }

    private Grade toEntity(GradeDto dto) {
        return new Grade(dto.getId(), dto.getLibelle(), dto.isCanManageTeam(), dto.isHasManager());
    }

    public List<GradeDto> getAllGrades() {
        return gradeRepository.findAll().stream().map(this::toDTO).collect(Collectors.toList());
    }

    public Page<GradeDto> getAllGrades(Pageable pageable) {
        return gradeRepository.findAll(pageable).map(this::toDTO);
    }

    public GradeDto getGradeById(Long id) {
        return gradeRepository.findById(id).map(this::toDTO).orElse(null);
    }

    public GradeDto createGrade(GradeDto dto) {
        Grade saved = gradeRepository.save(toEntity(dto));
        return toDTO(saved);
    }

    public GradeDto updateGrade(Long id, GradeDto dto) {
        return gradeRepository.findById(id).map(existing -> {
            existing.setLibelle(dto.getLibelle());
            existing.setCanManageTeam(dto.isCanManageTeam());
            existing.setHasManager(dto.isHasManager());
            return toDTO(gradeRepository.save(existing));
        }).orElse(null);
    }

    public boolean deleteGrade(Long id) {
        if (!gradeRepository.existsById(id)) return false;
        gradeRepository.deleteById(id);
        return true;
    }
}
