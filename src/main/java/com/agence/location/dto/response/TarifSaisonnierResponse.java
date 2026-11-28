package com.agence.location.dto.response;

import java.math.BigDecimal;
import java.time.LocalDate;

public record TarifSaisonnierResponse(
        Long id,
        String nom,
        LocalDate dateDebut,
        LocalDate dateFin,
        BigDecimal coefficient,
        Long categorieId) {
}
