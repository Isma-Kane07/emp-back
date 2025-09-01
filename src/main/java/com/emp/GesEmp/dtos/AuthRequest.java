package com.emp.GesEmp.dtos;

import lombok.Data;

@Data
public class AuthRequest {
    private String username;
    private String password;
}