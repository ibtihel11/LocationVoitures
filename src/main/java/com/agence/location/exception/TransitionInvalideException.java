package com.agence.location.exception;

import com.agence.location.entities.enums.StatutReservation;

/** R5 : transition de statut interdite. */
public class TransitionInvalideException extends BusinessException {

    public TransitionInvalideException(StatutReservation actuel, StatutReservation cible) {
        super("TRANSITION_INVALIDE",
                "Transition de statut invalide : " + actuel + " -> " + cible);
    }
}
