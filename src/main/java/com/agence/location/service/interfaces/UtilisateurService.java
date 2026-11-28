package com.agence.location.service.interfaces;

import com.agence.location.dto.request.CreateUtilisateurRequest;
import com.agence.location.dto.response.UtilisateurResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface UtilisateurService {

    UtilisateurResponse creer(CreateUtilisateurRequest request);

    Page<UtilisateurResponse> lister(Pageable pageable);

    UtilisateurResponse changerActivation(Long id, boolean actif);
}
