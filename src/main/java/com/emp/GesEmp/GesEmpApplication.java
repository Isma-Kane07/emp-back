package com.emp.GesEmp;

import com.emp.GesEmp.services.AdminService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class GesEmpApplication {

    public static void main(String[] args) {
        SpringApplication.run(GesEmpApplication.class, args);
    }

    // Crée un admin initial pour tester le login
    @Bean
    CommandLineRunner initAdmin(AdminService adminService) {
        return args -> {
            if (adminService.getByUsername("admin") == null) {
                adminService.createAdmin("admin", "test1234"); // username/password
                System.out.println("Admin initial créé : admin / test1234");
            }
        };
    }
}
