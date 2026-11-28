package com.agence.location.dto.response;

import com.agence.location.entities.enums.ModePaiement;
import com.agence.location.entities.enums.TypePaiement;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record PaiementResponse(
        Long id,
        Long reservationId,
        BigDecimal montant,
        LocalDateTime datePaiement,
        TypePaiement type,
        ModePaiement mode) {
}
