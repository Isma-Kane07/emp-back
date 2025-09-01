package com.emp.GesEmp.dtos;

import lombok.Data;
import java.time.LocalDate;

@Data
public class MissionDto {
    private Long id;
    private String description;
    private String lieu;
    private String dateDebut;
    private String dateFin;
    private String statut;
    private Long employeId;
}
