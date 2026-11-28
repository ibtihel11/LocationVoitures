package com.agence.location.dto.request;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record OptionReservationRequest(
        @NotNull Long optionId,
        @NotNull @Min(1) @Max(10) Integer quantite) {
}
