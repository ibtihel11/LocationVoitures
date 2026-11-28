package com.agence.location.dto.response;

import java.math.BigDecimal;

/** Résultat du retour d'un véhicule (R7, R8, R9). */
public record RetourResponse(
        ContratResponse contrat,
        BigDecimal totalFrais,
        boolean vehiculeTransfere,
        boolean vehiculePasseEnMaintenance) {
}
