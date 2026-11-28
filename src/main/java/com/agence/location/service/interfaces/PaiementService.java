package com.agence.location.service.interfaces;

import com.agence.location.dto.request.PaiementRequest;
import com.agence.location.dto.response.PaiementResponse;

import java.util.List;

public interface PaiementService {

    /** Enregistre un paiement ; un acompte de 30 % confirme la réservation (R5). */
    PaiementResponse enregistrer(PaiementRequest request);

    List<PaiementResponse> listerParReservation(Long reservationId);
}
