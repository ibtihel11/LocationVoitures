package com.agence.location.dao;

import com.agence.location.entities.Reservation;
import com.agence.location.entities.enums.StatutReservation;
import jakarta.persistence.criteria.JoinType;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDate;

/** Critères combinables pour la recherche multicritères des réservations. */
public final class ReservationSpecifications {

    private ReservationSpecifications() {
    }

    public static Specification<Reservation> clientId(Long clientId) {
        return (root, query, cb) -> clientId == null ? null
                : cb.equal(root.get("client").get("id"), clientId);
    }

    public static Specification<Reservation> vehiculeId(Long vehiculeId) {
        return (root, query, cb) -> vehiculeId == null ? null
                : cb.equal(root.get("vehicule").get("id"), vehiculeId);
    }

    public static Specification<Reservation> statut(StatutReservation statut) {
        return (root, query, cb) -> statut == null ? null : cb.equal(root.get("statut"), statut);
    }

    /** Réservations qui commencent à partir du début du jour {@code du}. */
    public static Specification<Reservation> du(LocalDate du) {
        return (root, query, cb) -> du == null ? null
                : cb.greaterThanOrEqualTo(root.get("dateDebut"), du.atStartOfDay());
    }

    /** Réservations qui se terminent au plus tard à la fin du jour {@code au}. */
    public static Specification<Reservation> au(LocalDate au) {
        return (root, query, cb) -> au == null ? null
                : cb.lessThan(root.get("dateFin"), au.plusDays(1).atStartOfDay());
    }

    /** Agence de départ ou de retour. */
    public static Specification<Reservation> agence(Long agenceId) {
        return (root, query, cb) -> {
            if (agenceId == null) {
                return null;
            }
            return cb.or(
                    cb.equal(root.join("agenceDepart", JoinType.INNER).get("id"), agenceId),
                    cb.equal(root.join("agenceRetour", JoinType.INNER).get("id"), agenceId));
        };
    }
}
