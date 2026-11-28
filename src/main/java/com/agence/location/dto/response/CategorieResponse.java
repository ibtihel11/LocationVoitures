package com.agence.location.dto.response;

import com.agence.location.entities.enums.CategorieType;

import java.math.BigDecimal;

public record CategorieResponse(Long id, CategorieType libelle, BigDecimal prixJournalier, BigDecimal caution) {
}
