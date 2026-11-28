package com.agence.location.dto.response;

import com.agence.location.entities.enums.TypeMaintenance;

import java.math.BigDecimal;
import java.time.LocalDate;

public record MaintenanceResponse(
        Long id,
        Long vehiculeId,
        TypeMaintenance type,
        LocalDate dateDebut,
        LocalDate dateFin,
        BigDecimal cout,
        String description) {
}
