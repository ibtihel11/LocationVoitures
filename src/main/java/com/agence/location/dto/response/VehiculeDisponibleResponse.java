package com.agence.location.dto.response;

import java.math.BigDecimal;

/** Résultat de la recherche de disponibilité : véhicule + prix calculé pour la période demandée. */
public record VehiculeDisponibleResponse(
        VehiculeResponse vehicule,
        int nbJours,
        BigDecimal prixTotal) {
}
