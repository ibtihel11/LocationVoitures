package com.agence.location.dao;

import com.agence.location.entities.Maintenance;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface MaintenanceRepository extends JpaRepository<Maintenance, Long> {

    List<Maintenance> findByVehiculeIdOrderByDateDebutDesc(Long vehiculeId);

    /** R1 : maintenance (terminée ou en cours) qui chevauche la période. */
    @Query("""
            select count(m) > 0 from Maintenance m
            where m.vehicule.id = :vehiculeId
              and m.dateDebut <= :fin
              and (m.dateFin is null or m.dateFin >= :debut)
            """)
    boolean existeChevauchement(@Param("vehiculeId") Long vehiculeId,
                                @Param("debut") LocalDate debut,
                                @Param("fin") LocalDate fin);

    /** Maintenance encore ouverte pour un véhicule. */
    List<Maintenance> findByVehiculeIdAndDateFinIsNull(Long vehiculeId);
}
