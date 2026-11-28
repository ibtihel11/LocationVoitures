package com.agence.location.service.interfaces;

import com.agence.location.dto.request.OptionRequest;
import com.agence.location.dto.response.OptionResponse;

import java.util.List;

public interface OptionService {

    OptionResponse creer(OptionRequest request);

    OptionResponse modifier(Long id, OptionRequest request);

    List<OptionResponse> lister();

    void supprimer(Long id);
}
