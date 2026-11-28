package com.agence.location.dto.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class PeriodeValideValidator implements ConstraintValidator<PeriodeValide, PeriodeAvecDates> {

    @Override
    public boolean isValid(PeriodeAvecDates value, ConstraintValidatorContext context) {
        if (value == null || value.dateDebut() == null || value.dateFin() == null) {
            return true; // les @NotNull des champs gèrent ce cas
        }
        return value.dateFin().isAfter(value.dateDebut());
    }
}
