package com.agence.location.dto.request;

import com.agence.location.dto.validation.PeriodeAvecDates;
import com.agence.location.dto.validation.PeriodeValide;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Création / simulation d'une réservation. {@code clientId} est ignoré pour un CLIENT
 * (la réservation est toujours faite pour son propre profil).
 */
@PeriodeValide
public record CreateReservationRequest(
        Long clientId,
        @NotNull Long vehiculeId,
        @NotNull Long agenceDepartId,
        @NotNull Long agenceRetourId,
        @NotNull @Future LocalDateTime dateDebut,
        @NotNull LocalDateTime dateFin,
        @Valid List<OptionReservationRequest> options) implements PeriodeAvecDates {
}
