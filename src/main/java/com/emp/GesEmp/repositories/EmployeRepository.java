package com.emp.GesEmp.repositories;

import com.emp.GesEmp.entities.Employe;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface EmployeRepository extends JpaRepository<Employe, Long> {
    Optional<Employe> findByMatricule(String matricule);
    long countByDepartementId(Long departementId);
    Optional<Employe> findTopByOrderByIdDesc();
    Optional<Employe> findByMail(String mail);
    // Recherche par nom ou matricule
    @Query("SELECT e FROM Employe e WHERE " +
            "LOWER(e.nom) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
            "LOWER(e.prenom) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
            "LOWER(e.matricule) LIKE LOWER(CONCAT('%', :searchTerm, '%'))")
    List<Employe> searchByNomPrenomOrMatricule(@Param("searchTerm") String searchTerm);
}