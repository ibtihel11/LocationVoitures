package com.agence.location.dto.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.*;

/** La date de fin doit être strictement postérieure à la date de début. */
@Documented
@Constraint(validatedBy = PeriodeValideValidator.class)
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
public @interface PeriodeValide {

    String message() default "La date de fin doit être postérieure à la date de début";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
