package com.emp.GesEmp.repositories;

import com.emp.GesEmp.entities.Mission;
import com.emp.GesEmp.entities.StatutMission;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface MissionRepository extends JpaRepository<Mission, Long> {
    Page<Mission> findAll(Pageable pageable);

    // Recherche par statut

    // Recherche par statut avec pagination
    @Query("SELECT m FROM Mission m WHERE m.statut = :statut")
    Page<Mission> findByStatut(@Param("statut") StatutMission statut, Pageable pageable);
}