package com.agence.location.dto.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.agence.location.entities.enums.StatutReservation;
import com.agence.location.entities.enums.StatutVehicule;

import java.math.BigDecimal;
import java.util.Map;

/**
 * Statistiques. Les champs commerciaux (réservations, chiffre d'affaires) ne sont renseignés
 * que pour l'ADMIN ; le GESTIONNAIRE_FLOTTE ne voit que la flotte.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record StatistiquesResponse(
        long nbVehicules,
        Map<StatutVehicule, Long> vehiculesParStatut,
        Map<StatutReservation, Long> reservationsParStatut,
        BigDecimal chiffreAffaires,
        BigDecimal totalRembourse) {
}
