package com.agence.location.service.impl;

import com.agence.location.entities.Reservation;
import com.agence.location.service.interfaces.NotificationService;
import com.agence.location.util.Montants;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.time.format.DateTimeFormatter;

/**
 * Le contenu du message est construit dans la transaction (accès aux associations LAZY),
 * l'envoi n'a lieu qu'après validation de la transaction. Un échec d'envoi n'annule jamais la métier.
 */
@Slf4j
@Service
public class NotificationServiceImpl implements NotificationService {

    private static final DateTimeFormatter FORMAT = DateTimeFormatter.ofPattern("dd/MM/yyyy 'à' HH:mm");

    private final ObjectProvider<JavaMailSender> mailSender;
    private final String from;
    private final boolean enabled;

    public NotificationServiceImpl(ObjectProvider<JavaMailSender> mailSender,
                                   @Value("${app.mail.from}") String from,
                                   @Value("${app.mail.enabled:true}") boolean enabled) {
        this.mailSender = mailSender;
        this.from = from;
        this.enabled = enabled;
    }

    @Override
    public void notifierConfirmation(Reservation r) {
        String corps = "Bonjour " + r.getClient().getPrenom() + ",\n\n"
                + "Votre réservation n° " + r.getId() + " est enregistrée (statut : " + r.getStatut() + ").\n"
                + "Véhicule : " + r.getVehicule().getMarque() + " " + r.getVehicule().getModele() + "\n"
                + "Départ : " + r.getDateDebut().format(FORMAT) + " - " + r.getAgenceDepart().getNom() + "\n"
                + "Retour : " + r.getDateFin().format(FORMAT) + " - " + r.getAgenceRetour().getNom() + "\n"
                + "Montant estimé : " + r.getMontantEstime() + " €\n"
                + "Acompte à régler pour confirmer : " + Montants.acompte(r.getMontantEstime()) + " €\n\n"
                + "Cordialement,\nL'équipe Location de voitures";
        envoyerApresCommit(r.getClient().getEmail(), "Confirmation de votre réservation n° " + r.getId(), corps);
    }

    @Override
    public void notifierRappelDepart(Reservation r) {
        String corps = "Bonjour " + r.getClient().getPrenom() + ",\n\n"
                + "Rappel : votre location commence demain, le " + r.getDateDebut().format(FORMAT)
                + " à l'agence " + r.getAgenceDepart().getNom() + ".\n"
                + "Véhicule : " + r.getVehicule().getMarque() + " " + r.getVehicule().getModele() + ".\n"
                + "Pensez à apporter votre permis de conduire et une pièce d'identité.\n\n"
                + "À bientôt !";
        envoyerApresCommit(r.getClient().getEmail(), "Rappel : départ demain (réservation n° " + r.getId() + ")", corps);
    }

    @Override
    public void notifierRappelRetour(Reservation r) {
        String corps = "Bonjour " + r.getClient().getPrenom() + ",\n\n"
                + "Rappel : votre véhicule doit être restitué demain, le " + r.getDateFin().format(FORMAT)
                + " à l'agence " + r.getAgenceRetour().getNom() + ".\n"
                + "Tout retard est facturé 1,5 fois le tarif journalier par jour entamé.\n\n"
                + "Merci et bonne route !";
        envoyerApresCommit(r.getClient().getEmail(), "Rappel : retour demain (réservation n° " + r.getId() + ")", corps);
    }

    private void envoyerApresCommit(String destinataire, String sujet, String corps) {
        if (!enabled) {
            return;
        }
        if (TransactionSynchronizationManager.isSynchronizationActive()) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCommit() {
                    envoyer(destinataire, sujet, corps);
                }
            });
        } else {
            envoyer(destinataire, sujet, corps);
        }
    }

    private void envoyer(String destinataire, String sujet, String corps) {
        JavaMailSender sender = mailSender.getIfAvailable();
        if (sender == null) {
            log.warn("Aucun serveur e-mail configuré : message « {} » non envoyé.", sujet);
            return;
        }
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(from);
            message.setTo(destinataire);
            message.setSubject(sujet);
            message.setText(corps);
            sender.send(message);
        } catch (Exception e) {
            log.error("Échec d'envoi de l'e-mail « {} » à {} : {}", sujet, destinataire, e.getMessage());
        }
    }
}
