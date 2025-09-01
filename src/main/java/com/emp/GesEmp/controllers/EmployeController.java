package com.emp.GesEmp.controllers;

import com.emp.GesEmp.dtos.EmployeDto;
import com.emp.GesEmp.services.EmployeService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@PreAuthorize("hasRole('ADMIN')")

@CrossOrigin(origins = "http://localhost:4200")
@RestController
@RequestMapping("/employes")
public class EmployeController {

    private final EmployeService employeService;

    public EmployeController(EmployeService employeService) {
        this.employeService = employeService;
    }

    @GetMapping
    public List<EmployeDto> getAllEmployes() {
        return employeService.getAllEmployes();
    }

    @GetMapping("/paginated")
    public ResponseEntity<Page<EmployeDto>> getAllEmployesPaginated(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size
    ) {
        Page<EmployeDto> result = employeService.getAllEmployes(PageRequest.of(page, size));
        return ResponseEntity.ok(result);
    }
    @GetMapping("/search")
    public List<EmployeDto> searchEmployes(@RequestParam String q) {
        return employeService.searchEmployes(q);
    }

    @GetMapping("/{id}")
    public ResponseEntity<EmployeDto> getEmployeById(@PathVariable Long id) {
        EmployeDto dto = employeService.getEmployeById(id);
        if (dto == null) return ResponseEntity.notFound().build();
        return ResponseEntity.ok(dto);
    }

    @PostMapping("/create")
    public ResponseEntity<EmployeDto> createEmploye(@RequestBody EmployeDto dto) {
        EmployeDto created = employeService.createEmploye(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PutMapping("/update/{id}")
    public ResponseEntity<EmployeDto> updateEmploye(@PathVariable Long id, @RequestBody EmployeDto dto) {
        EmployeDto updated = employeService.updateEmploye(id, dto);
        if (updated == null) return ResponseEntity.notFound().build();
        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/delete/{id}")
    public ResponseEntity<Void> deleteEmploye(@PathVariable Long id) {
        boolean deleted = employeService.deleteEmploye(id);
        if (!deleted) return ResponseEntity.notFound().build();
        return ResponseEntity.noContent().build();
    }
}
