package com.agence.location.dto.response;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/** Résultat du calcul de prix (R4) sans enregistrement. */
public record SimulationResponse(
        int nbJours,
        BigDecimal prixBase,
        BigDecimal montantOptions,
        BigDecimal tauxRemise,
        BigDecimal montantRemise,
        BigDecimal total,
        BigDecimal acompte,
        BigDecimal caution,
        List<JourTarifaire> detailJours) {

    /** Prix d'un jour donné après application du coefficient saisonnier. */
    public record JourTarifaire(LocalDate jour, BigDecimal coefficient, BigDecimal prix) {
    }
}
