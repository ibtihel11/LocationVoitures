package com.agence.location.dto.request;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;

/** Remise du véhicule : le kilométrage de départ est lu sur le véhicule. */
public record CreateContratRequest(
        @Min(0) @Max(100) Integer niveauCarburantDepart,
        @Size(max = 1000) String observations) {
}
