package com.agence.location.service.interfaces;

import com.agence.location.dto.request.CreateContratRequest;
import com.agence.location.dto.request.RetourRequest;
import com.agence.location.dto.response.ContratResponse;
import com.agence.location.dto.response.RetourResponse;

public interface ContratService {

    /** R5 : remise des clés (CONFIRMEE -> EN_COURS), création du contrat. */
    ContratResponse remettreVehicule(Long reservationId, CreateContratRequest request);

    /** R5, R7, R8, R9 : retour du véhicule (EN_COURS -> TERMINEE). */
    RetourResponse retournerVehicule(Long contratId, RetourRequest request);

    ContratResponse trouver(Long contratId);
}
