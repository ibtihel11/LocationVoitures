package com.agence.location.dto.request;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.LocalDate;

public record TarifSaisonnierRequest(
        String nom,
        @NotNull LocalDate dateDebut,
        @NotNull LocalDate dateFin,
        @NotNull @DecimalMin("0.10") @DecimalMax("5.00") BigDecimal coefficient,
        /** Null = applicable à toutes les catégories. */
        Long categorieId) {
}
