package com.agence.location.service.interfaces;

import com.agence.location.dto.request.ClientRequest;
import com.agence.location.dto.response.ClientResponse;
import com.agence.location.dto.response.ReservationResumeResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface ClientService {

    ClientResponse creer(ClientRequest request);

    ClientResponse modifier(Long id, ClientRequest request);

    ClientResponse trouver(Long id);

    /** Profil du client connecté. */
    ClientResponse monProfil();

    Page<ClientResponse> lister(Pageable pageable);

    /** R10 : suppression logique. */
    void supprimer(Long id);

    /** Historique complet de location d'un client. */
    List<ReservationResumeResponse> historique(Long clientId);
}
