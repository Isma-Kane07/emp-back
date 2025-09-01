package com.emp.GesEmp.controllers;

import com.emp.GesEmp.dtos.DepartementDto;
import com.emp.GesEmp.services.DepartementService;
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
@RequestMapping("/departements")
public class DepartementController {

    private final com.emp.GesEmp.services.DepartementService departementService;

    public DepartementController(DepartementService departementService) {
        this.departementService = departementService;
    }

    @GetMapping
    public List<DepartementDto> getAllDepartements() {
        return departementService.getAllDepartements();
    }

    @GetMapping("/taille-actuelle/{id}")
    public ResponseEntity<Integer> getTailleActuelle(@PathVariable Long id) {
        int taille = departementService.getTailleActuelle(id);
        return ResponseEntity.ok(taille);
    }

    @GetMapping("/paginated")
    public ResponseEntity<Page<DepartementDto>> getAllDepartementsPaginated(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size
    ) {
        Page<DepartementDto> result = departementService.getAllDepartements(PageRequest.of(page, size));
        return ResponseEntity.ok(result);
    }

    @GetMapping("/{id}")
    public ResponseEntity<DepartementDto> getDepartementById(@PathVariable Long id) {
        DepartementDto dto = departementService.getDepartementById(id);
        if (dto == null) return ResponseEntity.notFound().build();
        return ResponseEntity.ok(dto);
    }

    @PostMapping("/create")
    public ResponseEntity<DepartementDto> createDepartement(@RequestBody DepartementDto dto) {
        DepartementDto created = departementService.createDepartement(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PutMapping("/update/{id}")
    public ResponseEntity<DepartementDto> updateDepartement(@PathVariable Long id, @RequestBody DepartementDto dto) {
        DepartementDto updated = departementService.updateDepartement(id, dto);
        if (updated == null) return ResponseEntity.notFound().build();
        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/delete/{id}")
    public ResponseEntity<Void> deleteDepartement(@PathVariable Long id) {
        boolean deleted = departementService.deleteDepartement(id);
        if (!deleted) return ResponseEntity.notFound().build();
        return ResponseEntity.noContent().build();
    }
}
