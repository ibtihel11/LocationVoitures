package com.agence.location.dto.request;

import com.agence.location.dto.validation.Immatriculation;
import com.agence.location.entities.enums.BoiteVitesse;
import com.agence.location.entities.enums.Carburant;
import com.agence.location.entities.enums.StatutVehicule;
import jakarta.validation.constraints.*;

public record VehiculeRequest(
        @NotBlank @Immatriculation String immatriculation,
        @NotBlank String marque,
        @NotBlank String modele,
        @Min(1990) @Max(2100) Integer annee,
        @NotNull @PositiveOrZero Integer kilometrage,
        @NotNull Carburant carburant,
        @NotNull BoiteVitesse boiteVitesse,
        @NotNull @Min(1) @Max(20) Integer nbPlaces,
        StatutVehicule statut,
        @NotNull Long agenceId,
        @NotNull Long categorieId) {
}
