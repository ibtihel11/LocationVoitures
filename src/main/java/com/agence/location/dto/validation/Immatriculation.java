package com.agence.location.dto.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.*;

/**
 * Format d'immatriculation accepté : « 123 TUN 4567 » (tunisien) ou « AB-123-CD » (SIV).
 */
@Documented
@Constraint(validatedBy = ImmatriculationValidator.class)
@Target({ElementType.FIELD, ElementType.RECORD_COMPONENT, ElementType.PARAMETER})
@Retention(RetentionPolicy.RUNTIME)
public @interface Immatriculation {

    String message() default "Format d'immatriculation invalide (ex. « 123 TUN 4567 » ou « AB-123-CD »)";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
