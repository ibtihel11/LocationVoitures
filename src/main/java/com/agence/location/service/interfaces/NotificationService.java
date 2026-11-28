package com.agence.location.service.interfaces;

import com.agence.location.entities.Reservation;

/** Notifications par e-mail (envoyées après validation de la transaction en cours). */
public interface NotificationService {

    void notifierConfirmation(Reservation reservation);

    void notifierRappelDepart(Reservation reservation);

    void notifierRappelRetour(Reservation reservation);
}
