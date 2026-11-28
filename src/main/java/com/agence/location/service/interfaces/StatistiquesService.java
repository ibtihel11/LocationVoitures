package com.agence.location.service.interfaces;

import com.agence.location.dto.response.StatistiquesResponse;

public interface StatistiquesService {

    /** ADMIN : tout ; GESTIONNAIRE_FLOTTE : flotte uniquement. */
    StatistiquesResponse calculer();
}
