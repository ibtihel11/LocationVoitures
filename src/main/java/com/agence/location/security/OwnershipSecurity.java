package com.agence.location.security;

import com.agence.location.dao.ClientRepository;
import com.agence.location.dao.ContratRepository;
import com.agence.location.dao.ReservationRepository;
import com.agence.location.entities.enums.RoleNom;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/**
 * Expressions personnalisées pour @PreAuthorize, par exemple :
 * {@code @PreAuthorize("@ownership.canReadReservation(#id)")}.
 * <ul>
 *   <li>un client n'accède jamais aux données d'un autre client ;</li>
 *   <li>un agent n'agit que sur les réservations de son agence (départ ou retour).</li>
 * </ul>
 */
@Component("ownership")
@RequiredArgsConstructor
public class OwnershipSecurity {

    private final CurrentUser currentUser;
    private final ClientRepository clientRepository;
    private final ReservationRepository reservationRepository;
    private final ContratRepository contratRepository;

    /** Le profil client demandé est celui de l'utilisateur connecté. */
    public boolean ownsClient(Long clientId) {
        return clientId != null
                && clientRepository.existsByIdAndUtilisateurId(clientId, currentUser.principal().getId());
    }

    /** ADMIN et AGENT voient tous les clients ; un CLIENT uniquement son propre profil. */
    public boolean canAccessClient(Long clientId) {
        if (currentUser.hasRole(RoleNom.ADMIN) || currentUser.hasRole(RoleNom.AGENT)) {
            return true;
        }
        return currentUser.hasRole(RoleNom.CLIENT) && ownsClient(clientId);
    }

    /** Lecture : ADMIN, GESTIONNAIRE_FLOTTE, agent de l'agence, client propriétaire. */
    public boolean canReadReservation(Long reservationId) {
        if (currentUser.hasRole(RoleNom.ADMIN) || currentUser.hasRole(RoleNom.GESTIONNAIRE_FLOTTE)) {
            return true;
        }
        return agentInAgency(reservationId) || clientOwns(reservationId);
    }

    /** Écriture (annulation, paiement...) : ADMIN, agent de l'agence, client propriétaire. */
    public boolean canActOnReservation(Long reservationId) {
        if (currentUser.hasRole(RoleNom.ADMIN)) {
            return true;
        }
        return agentInAgency(reservationId) || clientOwns(reservationId);
    }

    /** Remise / retour du véhicule (contrats) : agent de l'agence uniquement (l'ADMIN est en lecture seule). */
    public boolean canHandleVehicle(Long reservationId) {
        return agentInAgency(reservationId);
    }

    /** Paiements : ADMIN, agent de l'agence, client propriétaire (le GESTIONNAIRE_FLOTTE n'a pas accès). */
    public boolean canReadPaiements(Long reservationId) {
        if (currentUser.hasRole(RoleNom.ADMIN)) {
            return true;
        }
        return agentInAgency(reservationId) || clientOwns(reservationId);
    }

    /** Enregistrement d'un paiement : ADMIN ou agent de l'agence concernée. */
    public boolean canRegisterPaiement(Long reservationId) {
        return currentUser.hasRole(RoleNom.ADMIN) || agentInAgency(reservationId);
    }

    public boolean canReadContrat(Long contratId) {
        return contratRepository.findReservationIdById(contratId)
                .map(this::canReadReservation).orElse(false);
    }

    public boolean canHandleContrat(Long contratId) {
        return contratRepository.findReservationIdById(contratId)
                .map(this::canHandleVehicle).orElse(false);
    }

    private boolean agentInAgency(Long reservationId) {
        if (reservationId == null || !currentUser.hasRole(RoleNom.AGENT)) {
            return false;
        }
        return currentUser.agenceId()
                .map(agenceId -> reservationRepository.existsByIdAndAgence(reservationId, agenceId))
                .orElse(false);
    }

    private boolean clientOwns(Long reservationId) {
        if (reservationId == null || !currentUser.hasRole(RoleNom.CLIENT)) {
            return false;
        }
        return reservationRepository.existsByIdAndClientUtilisateurId(
                reservationId, currentUser.principal().getId());
    }
}
