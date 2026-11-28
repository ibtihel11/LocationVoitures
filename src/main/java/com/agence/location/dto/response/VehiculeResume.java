package com.agence.location.dto.response;

import com.agence.location.entities.enums.CategorieType;

public record VehiculeResume(
        Long id,
        String immatriculation,
        String marque,
        String modele,
        CategorieType categorie) {
}
