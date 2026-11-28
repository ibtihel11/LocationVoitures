package com.agence.location.dao;

import com.agence.location.entities.Reservation;
import com.agence.location.entities.enums.StatutReservation;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface ReservationRepository extends JpaRepository<Reservation, Long>,
        JpaSpecificationExecutor<Reservation> {

    /** Chargement complet d'une réservation en une seule requête (évite le N+1). */
    @EntityGraph(attributePaths = {"client", "vehicule", "vehicule.categorie", "vehicule.agence",
            "agenceDepart", "agenceRetour", "lignesOptions", "lignesOptions.option"})
    Optional<Reservation> findWithDetailsById(Long id);

    /** Recherche multicritères paginée (Specification) : les associations ManyToOne sont jointes. */
    @Override
    @EntityGraph(attributePaths = {"client", "vehicule", "vehicule.categorie",
            "agenceDepart", "agenceRetour"})
    Page<Reservation> findAll(Specification<Reservation> spec, Pageable pageable);

    @EntityGraph(attributePaths = {"vehicule", "vehicule.categorie", "agenceDepart", "agenceRetour"})
    List<Reservation> findByClientIdOrderByDateDebutDesc(Long clientId);

    /** R1 : chevauchement avec une réservation active du même véhicule. */
    @Query("""
            select count(r) > 0 from Reservation r
            where r.vehicule.id = :vehiculeId
              and r.statut in :statuts
              and r.dateDebut < :fin and r.dateFin > :debut
              and (:excludeId is null or r.id <> :excludeId)
            """)
    boolean existeChevauchement(@Param("vehiculeId") Long vehiculeId,
                                @Param("debut") LocalDateTime debut,
                                @Param("fin") LocalDateTime fin,
                                @Param("statuts") Collection<StatutReservation> statuts,
                                @Param("excludeId") Long excludeId);

    /** Rappels : réservations confirmées dont le départ est dans la fenêtre donnée. */
    @EntityGraph(attributePaths = {"client", "vehicule", "agenceDepart"})
    List<Reservation> findByStatutAndRappelDepartEnvoyeFalseAndDateDebutBetween(
            StatutReservation statut, LocalDateTime debut, LocalDateTime fin);

    /** Rappels : locations en cours dont le retour est dans la fenêtre donnée. */
    @EntityGraph(attributePaths = {"client", "vehicule", "agenceRetour"})
    List<Reservation> findByStatutAndRappelRetourEnvoyeFalseAndDateFinBetween(
            StatutReservation statut, LocalDateTime debut, LocalDateTime fin);

    long countByStatut(StatutReservation statut);

    boolean existsByClientIdAndStatutIn(Long clientId, Collection<StatutReservation> statuts);

    boolean existsByVehiculeIdAndStatutIn(Long vehiculeId, Collection<StatutReservation> statuts);

    /** Contrôle de propriété : la réservation appartient au client lié à cet utilisateur. */
    boolean existsByIdAndClientUtilisateurId(Long id, Long utilisateurId);

    /** Contrôle d'agence : l'agence est celle de départ ou de retour de la réservation. */
    @Query("""
            select count(r) > 0 from Reservation r
            where r.id = :id
              and (r.agenceDepart.id = :agenceId or r.agenceRetour.id = :agenceId)
            """)
    boolean existsByIdAndAgence(@Param("id") Long id, @Param("agenceId") Long agenceId);
}
