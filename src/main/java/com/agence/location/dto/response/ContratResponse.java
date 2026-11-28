package com.agence.location.dto.response;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record ContratResponse(
        Long id,
        Long reservationId,
        LocalDateTime dateRemise,
        LocalDateTime dateRetourEffective,
        Integer kmDepart,
        Integer kmRetour,
        Integer niveauCarburantDepart,
        Integer niveauCarburantRetour,
        String observations,
        BigDecimal montantPenalite,
        BigDecimal montantKmSupplementaire,
        BigDecimal fraisTransfert) {
}
