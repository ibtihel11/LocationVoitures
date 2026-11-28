package com.agence.location.service.interfaces;

import com.agence.location.dto.request.TarifSaisonnierRequest;
import com.agence.location.dto.response.TarifSaisonnierResponse;

import java.util.List;

public interface TarifSaisonnierService {

    TarifSaisonnierResponse creer(TarifSaisonnierRequest request);

    TarifSaisonnierResponse modifier(Long id, TarifSaisonnierRequest request);

    List<TarifSaisonnierResponse> lister();

    void supprimer(Long id);
}
