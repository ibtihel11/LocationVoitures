package com.agence.location.dto.request;

import com.agence.location.entities.enums.TypeMaintenance;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;

public record MaintenanceRequest(
        @NotNull TypeMaintenance type,
        @NotNull LocalDate dateDebut,
        LocalDate dateFin,
        @DecimalMin("0.00") BigDecimal cout,
        @Size(max = 1000) String description) {
}
