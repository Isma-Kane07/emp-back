package com.emp.GesEmp.dtos;

import lombok.Data;
import java.time.LocalDate;

@Data
public class EmployeDto {
    private Long id;
    private String nom;
    private String prenom;
    private String matricule;
    private String tel;
    private String mail;
    private LocalDate dateEmbauche;
    private Long gradeId;
    private Long departementId;
}
