package com.agence.location.util;

import java.math.BigDecimal;
import java.math.RoundingMode;

/** Utilitaires de calcul monétaire partagés entre services et mappers. */
public final class Montants {

    public static final BigDecimal TAUX_ACOMPTE = new BigDecimal("0.30");

    private Montants() {
    }

    public static BigDecimal arrondir(BigDecimal montant) {
        return montant.setScale(2, RoundingMode.HALF_UP);
    }

    /** R5 : acompte = 30 % du montant estimé. */
    public static BigDecimal acompte(BigDecimal montantEstime) {
        return arrondir(montantEstime.multiply(TAUX_ACOMPTE));
    }
}
