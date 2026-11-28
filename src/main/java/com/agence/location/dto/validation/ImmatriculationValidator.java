package com.agence.location.dto.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import java.util.regex.Pattern;

public class ImmatriculationValidator implements ConstraintValidator<Immatriculation, String> {

    private static final Pattern TUNISIENNE = Pattern.compile("^\\d{1,3} ?TUN ?\\d{1,4}$");
    private static final Pattern SIV = Pattern.compile("^[A-Z]{2}-\\d{3}-[A-Z]{2}$");

    @Override
    public boolean isValid(String value, ConstraintValidatorContext context) {
        if (value == null || value.isBlank()) {
            return true; // @NotBlank gère l'absence
        }
        String v = value.trim().toUpperCase();
        return TUNISIENNE.matcher(v).matches() || SIV.matcher(v).matches();
    }
}
