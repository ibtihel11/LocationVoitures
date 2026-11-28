package com.agence.location.dto.response;

import com.agence.location.entities.enums.StatutReservation;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/** Détail complet d'une réservation (options incluses). */
public record ReservationResponse(
        Long id,
        LocalDateTime dateDebut,
        LocalDateTime dateFin,
        StatutReservation statut,
        BigDecimal montantEstime,
        BigDecimal acompte,
        LocalDateTime dateCreation,
        ClientResume client,
        VehiculeResume vehicule,
        AgenceResponse agenceDepart,
        AgenceResponse agenceRetour,
        List<LigneOptionResponse> options) {
}
