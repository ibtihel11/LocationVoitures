package com.agence.location.service.impl;

import com.agence.location.dao.AgenceRepository;
import com.agence.location.dao.ContratRepository;
import com.agence.location.dao.MaintenanceRepository;
import com.agence.location.dao.ReservationRepository;
import com.agence.location.dto.request.CreateContratRequest;
import com.agence.location.dto.request.RetourRequest;
import com.agence.location.dto.response.ContratResponse;
import com.agence.location.dto.response.RetourResponse;
import com.agence.location.entities.Agence;
import com.agence.location.entities.Contrat;
import com.agence.location.entities.Maintenance;
import com.agence.location.entities.Reservation;
import com.agence.location.entities.Vehicule;
import com.agence.location.entities.enums.StatutReservation;
import com.agence.location.entities.enums.StatutVehicule;
import com.agence.location.entities.enums.TypeMaintenance;
import com.agence.location.exception.BusinessException;
import com.agence.location.exception.ResourceNotFoundException;
import com.agence.location.exception.TransitionInvalideException;
import com.agence.location.mapper.ContratMapper;
import com.agence.location.service.interfaces.ContratService;
import com.agence.location.service.interfaces.TarificationService;
import com.agence.location.util.Montants;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class ContratServiceImpl implements ContratService {

    private static final BigDecimal COEFFICIENT_PENALITE = new BigDecimal("1.5");
    private static final long SECONDES_PAR_JOUR = 86_400L;

    private final ContratRepository contratRepository;
    private final ReservationRepository reservationRepository;
    private final AgenceRepository agenceRepository;
    private final MaintenanceRepository maintenanceRepository;
    private final TarificationService tarificationService;
    private final ContratMapper mapper;

    @Value("${app.metier.frais-transfert:50.00}")
    private BigDecimal fraisTransfert;

    @Value("${app.metier.km-inclus-par-jour:200}")
    private int kmInclusParJour;

    @Value("${app.metier.prix-km-supplementaire:0.20}")
    private BigDecimal prixKmSupplementaire;

    @Value("${app.metier.seuil-revision-km:15000}")
    private int seuilRevisionKm;

    // ------------------------------------------------------------------ remise (R5)

    @Override
    @Transactional
    public ContratResponse remettreVehicule(Long reservationId, CreateContratRequest request) {
        Reservation reservation = reservationRepository.findWithDetailsById(reservationId)
                .orElseThrow(() -> new ResourceNotFoundException("Réservation", reservationId));

        if (reservation.getStatut() != StatutReservation.CONFIRMEE) {
            throw new TransitionInvalideException(reservation.getStatut(), StatutReservation.EN_COURS);
        }
        if (contratRepository.existsByReservationId(reservationId)) {
            throw new BusinessException("CONTRAT_EXISTANT", "Un contrat existe déjà pour cette réservation.");
        }
        if (!LocalDateTime.now().isBefore(reservation.getDateFin())) {
            throw new BusinessException("RESERVATION_EXPIREE",
                    "La période de cette réservation est terminée : la remise n'est plus possible.");
        }
        Vehicule vehicule = reservation.getVehicule();
        if (vehicule.getStatut() != StatutVehicule.DISPONIBLE) {
            throw new BusinessException("VEHICULE_NON_DISPONIBLE",
                    "Le véhicule n'est pas disponible pour la remise (statut : " + vehicule.getStatut() + ").");
        }

        Contrat contrat = contratRepository.save(Contrat.builder()
                .reservation(reservation)
                .dateRemise(LocalDateTime.now())
                .kmDepart(vehicule.getKilometrage())
                .niveauCarburantDepart(request == null ? null : request.niveauCarburantDepart())
                .observations(request == null ? null : request.observations())
                .build());

        vehicule.setStatut(StatutVehicule.LOUE);
        reservation.setStatut(StatutReservation.EN_COURS);
        return mapper.toResponse(contrat);
    }

    // ------------------------------------------------------------------ retour (R5, R7, R8, R9)

    @Override
    @Transactional
    public RetourResponse retournerVehicule(Long contratId, RetourRequest request) {
        Contrat contrat = contratRepository.findWithDetailsById(contratId)
                .orElseThrow(() -> new ResourceNotFoundException("Contrat", contratId));
        Reservation reservation = contrat.getReservation();

        if (reservation.getStatut() != StatutReservation.EN_COURS || contrat.getDateRetourEffective() != null) {
            throw new TransitionInvalideException(reservation.getStatut(), StatutReservation.TERMINEE);
        }
        // R7 : le kilométrage de retour doit être supérieur ou égal à celui de départ
        if (request.kmRetour() < contrat.getKmDepart()) {
            throw new BusinessException("KILOMETRAGE_INVALIDE",
                    "Le kilométrage de retour (" + request.kmRetour()
                            + ") ne peut pas être inférieur au kilométrage de départ (" + contrat.getKmDepart() + ").");
        }
        LocalDateTime retour = request.dateRetourEffective() != null
                ? request.dateRetourEffective() : LocalDateTime.now();
        if (retour.isBefore(contrat.getDateRemise())) {
            throw new BusinessException("DATE_INVALIDE", "La date de retour précède la remise du véhicule.");
        }

        Vehicule vehicule = reservation.getVehicule();
        BigDecimal prixJournalier = vehicule.getCategorie().getPrixJournalier();

        BigDecimal penalite = calculerPenaliteRetard(reservation.getDateFin(), retour, prixJournalier);
        BigDecimal kmSupp = calculerKmSupplementaire(reservation, request.kmRetour() - contrat.getKmDepart());

        // R9 : retour dans une autre agence que celle de départ -> transfert + frais
        Agence agenceRetour = request.agenceRetourId() != null
                ? agenceRepository.findById(request.agenceRetourId())
                .orElseThrow(() -> new ResourceNotFoundException("Agence", request.agenceRetourId()))
                : reservation.getAgenceRetour();
        boolean transfert = !agenceRetour.getId().equals(reservation.getAgenceDepart().getId());
        BigDecimal frais = transfert ? Montants.arrondir(fraisTransfert) : BigDecimal.ZERO;

        contrat.setDateRetourEffective(retour);
        contrat.setKmRetour(request.kmRetour());
        contrat.setNiveauCarburantRetour(request.niveauCarburantRetour());
        if (request.observations() != null && !request.observations().isBlank()) {
            String precedent = contrat.getObservations();
            contrat.setObservations(precedent == null || precedent.isBlank()
                    ? request.observations() : precedent + " | Retour : " + request.observations());
        }
        contrat.setMontantPenalite(penalite);
        contrat.setMontantKmSupplementaire(kmSupp);
        contrat.setFraisTransfert(frais);

        // R8 : le véhicule redevient disponible, kilométrage mis à jour
        vehicule.setKilometrage(request.kmRetour());
        vehicule.setStatut(StatutVehicule.DISPONIBLE);
        if (transfert) {
            vehicule.setAgence(agenceRetour);
        }
        boolean maintenance = revisionRequise(vehicule);
        if (maintenance) {
            vehicule.setStatut(StatutVehicule.MAINTENANCE);
            vehicule.setKmDerniereRevision(request.kmRetour());
            maintenanceRepository.save(Maintenance.builder()
                    .vehicule(vehicule)
                    .type(TypeMaintenance.REVISION)
                    .dateDebut(LocalDate.now())
                    .description("Révision automatique : seuil de " + seuilRevisionKm + " km atteint ("
                            + request.kmRetour() + " km).")
                    .build());
        }

        reservation.setStatut(StatutReservation.TERMINEE);

        BigDecimal total = penalite.add(kmSupp).add(frais);
        return new RetourResponse(mapper.toResponse(contrat), total, transfert, maintenance);
    }

    @Override
    public ContratResponse trouver(Long contratId) {
        return mapper.toResponse(contratRepository.findWithDetailsById(contratId)
                .orElseThrow(() -> new ResourceNotFoundException("Contrat", contratId)));
    }

    // ------------------------------------------------------------------ calculs

    /** R7 : 1,5 × tarif journalier par jour de retard entamé. */
    BigDecimal calculerPenaliteRetard(LocalDateTime finPrevue, LocalDateTime retour, BigDecimal prixJournalier) {
        if (!retour.isAfter(finPrevue)) {
            return BigDecimal.ZERO;
        }
        long secondes = Duration.between(finPrevue, retour).getSeconds();
        long joursEntames = (secondes + SECONDES_PAR_JOUR - 1) / SECONDES_PAR_JOUR;
        return Montants.arrondir(prixJournalier.multiply(COEFFICIENT_PENALITE)
                .multiply(BigDecimal.valueOf(joursEntames)));
    }

    /** R7 : 0,20 € par km au-delà de 200 km par jour de location inclus. */
    BigDecimal calculerKmSupplementaire(Reservation reservation, int kmParcourus) {
        int jours = tarificationService.nbJours(reservation.getDateDebut(), reservation.getDateFin());
        long inclus = (long) kmInclusParJour * jours;
        long supplementaires = Math.max(0, kmParcourus - inclus);
        return Montants.arrondir(prixKmSupplementaire.multiply(BigDecimal.valueOf(supplementaires)));
    }

    /** R8 : un nouveau multiple du seuil de révision a été franchi depuis la dernière révision. */
    boolean revisionRequise(Vehicule vehicule) {
        return vehicule.getKilometrage() / seuilRevisionKm
                > vehicule.getKmDerniereRevision() / seuilRevisionKm;
    }
}
