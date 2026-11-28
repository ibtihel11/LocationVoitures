package com.agence.location.dto.response;

import com.agence.location.entities.enums.StatutReservation;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/** Version allégée (listes, recherches paginées, historique) : sans les options, donc sans N+1. */
public record ReservationResumeResponse(
        Long id,
        LocalDateTime dateDebut,
        LocalDateTime dateFin,
        StatutReservation statut,
        BigDecimal montantEstime,
        ClientResume client,
        VehiculeResume vehicule,
        AgenceResponse agenceDepart,
        AgenceResponse agenceRetour) {
}
