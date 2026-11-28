package com.agence.location.dao;

import com.agence.location.entities.Contrat;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface ContratRepository extends JpaRepository<Contrat, Long> {

    @EntityGraph(attributePaths = {"reservation", "reservation.client", "reservation.vehicule",
            "reservation.vehicule.categorie", "reservation.vehicule.agence",
            "reservation.agenceDepart", "reservation.agenceRetour"})
    Optional<Contrat> findWithDetailsById(Long id);

    boolean existsByReservationId(Long reservationId);

    @Query("select c.reservation.id from Contrat c where c.id = :id")
    Optional<Long> findReservationIdById(@Param("id") Long id);
}
