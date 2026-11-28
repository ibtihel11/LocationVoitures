package com.agence.location.dto.request;

import com.agence.location.entities.enums.ModePaiement;
import com.agence.location.entities.enums.TypePaiement;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record PaiementRequest(
        @NotNull Long reservationId,
        @NotNull @DecimalMin("0.01") BigDecimal montant,
        @NotNull TypePaiement type,
        @NotNull ModePaiement mode) {
}
