package com.agence.location.service.impl;

import com.agence.location.dao.ReservationRepository;
import com.agence.location.entities.Reservation;
import com.agence.location.entities.enums.StatutReservation;
import com.agence.location.service.interfaces.NotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/** Rappels e-mail la veille du départ et la veille du retour (chaque jour à 09h00). */
@Slf4j
@Component
@RequiredArgsConstructor
public class RappelScheduler {

    private final ReservationRepository reservationRepository;
    private final NotificationService notificationService;

    @Scheduled(cron = "${app.rappels.cron:0 0 9 * * *}")
    @Transactional
    public void envoyerRappels() {
        LocalDate demain = LocalDate.now().plusDays(1);
        LocalDateTime debutJour = demain.atStartOfDay();
        LocalDateTime finJour = demain.plusDays(1).atStartOfDay().minusNanos(1);

        List<Reservation> departs = reservationRepository
                .findByStatutAndRappelDepartEnvoyeFalseAndDateDebutBetween(
                        StatutReservation.CONFIRMEE, debutJour, finJour);
        for (Reservation r : departs) {
            notificationService.notifierRappelDepart(r);
            r.setRappelDepartEnvoye(true);
        }

        List<Reservation> retours = reservationRepository
                .findByStatutAndRappelRetourEnvoyeFalseAndDateFinBetween(
                        StatutReservation.EN_COURS, debutJour, finJour);
        for (Reservation r : retours) {
            notificationService.notifierRappelRetour(r);
            r.setRappelRetourEnvoye(true);
        }
        log.info("Rappels envoyés : {} départ(s), {} retour(s).", departs.size(), retours.size());
    }
}
