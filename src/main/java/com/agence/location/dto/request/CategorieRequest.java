package com.agence.location.dto.request;

import com.agence.location.entities.enums.CategorieType;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record CategorieRequest(
        @NotNull CategorieType libelle,
        @NotNull @DecimalMin(value = "0.01") BigDecimal prixJournalier,
        @NotNull @DecimalMin(value = "0.00") BigDecimal caution) {
}
