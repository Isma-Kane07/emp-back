package com.emp.GesEmp.dtos;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class GradeDto {
    private Long id;
    private String libelle;
    private boolean canManageTeam;
    private boolean hasManager;
}
