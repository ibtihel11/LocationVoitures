package com.agence.location.service.impl;

import com.agence.location.dao.PaiementRepository;
import com.agence.location.dao.ReservationRepository;
import com.agence.location.dto.request.PaiementRequest;
import com.agence.location.dto.response.PaiementResponse;
import com.agence.location.entities.Paiement;
import com.agence.location.entities.Reservation;
import com.agence.location.entities.enums.StatutReservation;
import com.agence.location.entities.enums.TypePaiement;
import com.agence.location.exception.BusinessException;
import com.agence.location.exception.ResourceNotFoundException;
import com.agence.location.mapper.PaiementMapper;
import com.agence.location.service.interfaces.PaiementService;
import com.agence.location.util.Montants;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class PaiementServiceImpl implements PaiementService {

    private static final Set<StatutReservation> ACTIVES =
            Set.of(StatutReservation.CONFIRMEE, StatutReservation.EN_COURS);

    private final PaiementRepository paiementRepository;
    private final ReservationRepository reservationRepository;
    private final PaiementMapper mapper;

    @Override
    @Transactional
    public PaiementResponse enregistrer(PaiementRequest request) {
        Reservation reservation = reservationRepository.findWithDetailsById(request.reservationId())
                .orElseThrow(() -> new ResourceNotFoundException("Réservation", request.reservationId()));
        BigDecimal montant = Montants.arrondir(request.montant());

        switch (request.type()) {
            case ACOMPTE -> traiterAcompte(reservation, montant);
            case SOLDE -> traiterSolde(reservation, montant);
            case CAUTION -> traiterCaution(reservation, montant);
            case PENALITE -> traiterPenalite(reservation, montant);
            case REMBOURSEMENT -> throw new BusinessException("REMBOURSEMENT_AUTOMATIQUE",
                    "Les remboursements sont générés automatiquement lors de l'annulation.");
        }

        Paiement paiement = paiementRepository.save(Paiement.builder()
                .reservation(reservation)
                .montant(montant)
                .type(request.type())
                .mode(request.mode())
                .build());

        // R5 : EN_ATTENTE -> CONFIRMEE dès que l'acompte de 30 % est entièrement payé
        if (request.type() == TypePaiement.ACOMPTE && reservation.getStatut() == StatutReservation.EN_ATTENTE) {
            BigDecimal verse = paiementRepository.totalParType(reservation.getId(), TypePaiement.ACOMPTE);
            if (verse.compareTo(Montants.acompte(reservation.getMontantEstime())) >= 0) {
                confirmer(reservation);
            }
        }
        return mapper.toResponse(paiement);
    }

    @Override
    public List<PaiementResponse> listerParReservation(Long reservationId) {
        if (!reservationRepository.existsById(reservationId)) {
            throw new ResourceNotFoundException("Réservation", reservationId);
        }
        return paiementRepository.findByReservationIdOrderByDatePaiementAsc(reservationId).stream()
                .map(mapper::toResponse)
                .toList();
    }

    // ------------------------------------------------------------------ règles par type

    private void traiterAcompte(Reservation r, BigDecimal montant) {
        if (r.getStatut() != StatutReservation.EN_ATTENTE) {
            throw new BusinessException("PAIEMENT_REFUSE",
                    "Un acompte ne peut être versé que pour une réservation EN_ATTENTE (statut : "
                            + r.getStatut() + ").");
        }
        if (r.getDateDebut().isBefore(java.time.LocalDateTime.now())) {
            throw new BusinessException("RESERVATION_PASSEE", "La date de début de cette réservation est dépassée.");
        }
        BigDecimal deja = paiementRepository.totalParType(r.getId(), TypePaiement.ACOMPTE);
        if (deja.add(montant).compareTo(r.getMontantEstime()) > 0) {
            throw new BusinessException("PAIEMENT_EXCESSIF",
                    "Le total des acomptes ne peut pas dépasser le montant estimé de la réservation.");
        }
    }

    private void traiterSolde(Reservation r, BigDecimal montant) {
        if (r.getStatut() != StatutReservation.CONFIRMEE && r.getStatut() != StatutReservation.EN_COURS
                && r.getStatut() != StatutReservation.TERMINEE) {
            throw new BusinessException("PAIEMENT_REFUSE",
                    "Le solde se règle après confirmation de la réservation (statut : " + r.getStatut() + ").");
        }
        BigDecimal deja = paiementRepository.totalParType(r.getId(), TypePaiement.ACOMPTE)
                .add(paiementRepository.totalParType(r.getId(), TypePaiement.SOLDE));
        if (deja.add(montant).compareTo(r.getMontantEstime()) > 0) {
            throw new BusinessException("PAIEMENT_EXCESSIF",
                    "Le total versé (acompte + solde) ne peut pas dépasser le montant estimé.");
        }
    }

    private void traiterCaution(Reservation r, BigDecimal montant) {
        if (!ACTIVES.contains(r.getStatut())) {
            throw new BusinessException("PAIEMENT_REFUSE",
                    "La caution se verse pour une réservation CONFIRMEE ou EN_COURS.");
        }
        BigDecimal cautionDue = r.getVehicule().getCategorie().getCaution();
        BigDecimal deja = paiementRepository.totalParType(r.getId(), TypePaiement.CAUTION);
        if (deja.add(montant).compareTo(cautionDue) > 0) {
            throw new BusinessException("PAIEMENT_EXCESSIF",
                    "Le montant dépasse la caution de la catégorie (" + cautionDue + " €).");
        }
    }

    private void traiterPenalite(Reservation r, BigDecimal montant) {
        if (r.getStatut() != StatutReservation.TERMINEE || r.getContrat() == null) {
            throw new BusinessException("PAIEMENT_REFUSE",
                    "Une pénalité ne se règle qu'après le retour du véhicule.");
        }
        BigDecimal frais = zeroSiNull(r.getContrat().getMontantPenalite())
                .add(zeroSiNull(r.getContrat().getMontantKmSupplementaire()))
                .add(zeroSiNull(r.getContrat().getFraisTransfert()));
        BigDecimal deja = paiementRepository.totalParType(r.getId(), TypePaiement.PENALITE);
        if (deja.add(montant).compareTo(frais) > 0) {
            throw new BusinessException("PAIEMENT_EXCESSIF",
                    "Le montant dépasse les frais facturés au retour (" + frais + " €).");
        }
    }

    /** Re-vérifie R1 : une autre réservation a pu être confirmée sur la même période entre-temps. */
    private void confirmer(Reservation r) {
        if (reservationRepository.existeChevauchement(r.getVehicule().getId(), r.getDateDebut(),
                r.getDateFin(), ACTIVES, r.getId())) {
            throw new BusinessException("VEHICULE_INDISPONIBLE",
                    "Le véhicule a été réservé entre-temps par un autre client : confirmation impossible.");
        }
        r.setStatut(StatutReservation.CONFIRMEE);
    }

    private BigDecimal zeroSiNull(BigDecimal v) {
        return v == null ? BigDecimal.ZERO : v;
    }
}
