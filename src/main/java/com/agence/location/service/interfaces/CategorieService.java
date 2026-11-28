package com.agence.location.service.interfaces;

import com.agence.location.dto.request.CategorieRequest;
import com.agence.location.dto.response.CategorieResponse;

import java.util.List;

public interface CategorieService {

    CategorieResponse creer(CategorieRequest request);

    CategorieResponse modifier(Long id, CategorieRequest request);

    CategorieResponse trouver(Long id);

    List<CategorieResponse> lister();

    void supprimer(Long id);
}
