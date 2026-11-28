package com.agence.location.service.interfaces;

import com.agence.location.dto.request.AgenceRequest;
import com.agence.location.dto.response.AgenceResponse;

import java.util.List;

public interface AgenceService {

    AgenceResponse creer(AgenceRequest request);

    AgenceResponse modifier(Long id, AgenceRequest request);

    AgenceResponse trouver(Long id);

    List<AgenceResponse> lister();

    void supprimer(Long id);
}
