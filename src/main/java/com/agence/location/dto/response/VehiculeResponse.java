package com.agence.location.dto.response;

import com.agence.location.entities.enums.BoiteVitesse;
import com.agence.location.entities.enums.Carburant;
import com.agence.location.entities.enums.CategorieType;
import com.agence.location.entities.enums.StatutVehicule;

import java.math.BigDecimal;

public record VehiculeResponse(
        Long id,
        String immatriculation,
        String marque,
        String modele,
        Integer annee,
        Integer kilometrage,
        Carburant carburant,
        BoiteVitesse boiteVitesse,
        Integer nbPlaces,
        StatutVehicule statut,
        Long agenceId,
        String agenceNom,
        Long categorieId,
        CategorieType categorie,
        BigDecimal prixJournalier) {
}
