package com.agence.location.dto.request;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;

public record RetourRequest(
        /** Par défaut : maintenant. */
        LocalDateTime dateRetourEffective,
        @NotNull @Min(0) Integer kmRetour,
        @Min(0) @Max(100) Integer niveauCarburantRetour,
        /** Agence où le véhicule est réellement rendu ; par défaut, l'agence de retour prévue. */
        Long agenceRetourId,
        @Size(max = 1000) String observations) {
}
