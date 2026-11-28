package com.agence.location.dto.validation;

import java.time.LocalDateTime;

/** Contrat implémenté par les DTO portant une période (utilisé par {@link PeriodeValide}). */
public interface PeriodeAvecDates {

    LocalDateTime dateDebut();

    LocalDateTime dateFin();
}
