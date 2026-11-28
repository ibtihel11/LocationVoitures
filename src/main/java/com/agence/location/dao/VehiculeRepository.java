package com.agence.location.dao;

import com.agence.location.entities.Vehicule;
import com.agence.location.entities.enums.Carburant;
import com.agence.location.entities.enums.CategorieType;
import com.agence.location.entities.enums.StatutVehicule;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface VehiculeRepository extends JpaRepository<Vehicule, Long> {

    @EntityGraph(attributePaths = {"agence", "categorie"})
    Optional<Vehicule> findByIdAndSupprimeFalse(Long id);

    @EntityGraph(attributePaths = {"agence", "categorie"})
    Page<Vehicule> findAllBySupprimeFalse(Pageable pageable);

    boolean existsByImmatriculation(String immatriculation);

    boolean existsByImmatriculationAndIdNot(String immatriculation, Long id);

    long countByStatutAndSupprimeFalse(StatutVehicule statut);

    long countBySupprimeFalse();

    /**
     * R1 + recherche : véhicules d'une agence sans réservation active
     * (CONFIRMEE / EN_COURS) ni maintenance qui chevauche la période.
     */
    @EntityGraph(attributePaths = {"agence", "categorie"})
    @Query("""
            select v from Vehicule v
            where v.supprime = false
              and v.statut <> com.agence.location.entities.enums.StatutVehicule.HORS_SERVICE
              and v.agence.id = :agenceId
              and (:categorie is null or v.categorie.libelle = :categorie)
              and (:carburant is null or v.carburant = :carburant)
              and (:nbPlaces is null or v.nbPlaces >= :nbPlaces)
              and not exists (
                    select r.id from Reservation r
                    where r.vehicule = v
                      and r.statut in (com.agence.location.entities.enums.StatutReservation.CONFIRMEE,
                                       com.agence.location.entities.enums.StatutReservation.EN_COURS)
                      and r.dateDebut < :fin and r.dateFin > :debut)
              and not exists (
                    select m.id from Maintenance m
                    where m.vehicule = v
                      and m.dateDebut <= :finDate
                      and (m.dateFin is null or m.dateFin >= :debutDate))
            order by v.categorie.prixJournalier, v.marque, v.modele
            """)
    List<Vehicule> rechercherDisponibles(@Param("agenceId") Long agenceId,
                                         @Param("debut") LocalDateTime debut,
                                         @Param("fin") LocalDateTime fin,
                                         @Param("debutDate") LocalDate debutDate,
                                         @Param("finDate") LocalDate finDate,
                                         @Param("categorie") CategorieType categorie,
                                         @Param("carburant") Carburant carburant,
                                         @Param("nbPlaces") Integer nbPlaces);
}
