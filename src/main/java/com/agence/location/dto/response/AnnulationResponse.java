package com.agence.location.dto.response;

import com.agence.location.entities.enums.StatutReservation;

import java.math.BigDecimal;

/** Résultat d'une annulation (R6). */
public record AnnulationResponse(
        Long reservationId,
        StatutReservation statut,
        BigDecimal acompteVerse,
        BigDecimal montantRembourse,
        BigDecimal montantRetenu) {
}
