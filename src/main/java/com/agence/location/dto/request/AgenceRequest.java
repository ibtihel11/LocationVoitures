package com.agence.location.dto.request;

import jakarta.validation.constraints.NotBlank;

public record AgenceRequest(
        @NotBlank String nom,
        @NotBlank String ville,
        String adresse,
        String telephone) {
}
