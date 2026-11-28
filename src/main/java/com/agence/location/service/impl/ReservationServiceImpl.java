package com.agence.location.service.impl;

import com.agence.location.dao.AgenceRepository;
import com.agence.location.dao.ClientRepository;
import com.agence.location.dao.MaintenanceRepository;
import com.agence.location.dao.OptionRepository;
import com.agence.location.dao.PaiementRepository;
import com.agence.location.dao.ReservationRepository;
import com.agence.location.dao.ReservationSpecifications;
import com.agence.location.dao.VehiculeRepository;
import com.agence.location.dto.request.CreateReservationRequest;
import com.agence.location.dto.request.OptionReservationRequest;
import com.agence.location.dto.response.AnnulationResponse;
import com.agence.location.dto.response.ReservationResponse;
import com.agence.location.dto.response.ReservationResumeResponse;
import com.agence.location.dto.response.SimulationResponse;
import com.agence.location.entities.Agence;
import com.agence.location.entities.Client;
import com.agence.location.entities.LigneOption;
import com.agence.location.entities.Option;
import com.agence.location.entities.Paiement;
import com.agence.location.entities.Reservation;
import com.agence.location.entities.Vehicule;
import com.agence.location.entities.enums.CategorieType;
import com.agence.location.entities.enums.ModePaiement;
import com.agence.location.entities.enums.RoleNom;
import com.agence.location.entities.enums.StatutReservation;
import com.agence.location.entities.enums.StatutVehicule;
import com.agence.location.entities.enums.TypePaiement;
import com.agence.location.exception.BusinessException;
import com.agence.location.exception.ResourceNotFoundException;
import com.agence.location.exception.TransitionInvalideException;
import com.agence.location.mapper.ReservationMapper;
import com.agence.location.security.CurrentUser;
import com.agence.location.service.interfaces.NotificationService;
import com.agence.location.service.interfaces.ReservationService;
import com.agence.location.service.interfaces.TarificationService;
import com.agence.location.service.interfaces.TarificationService.OptionChoisie;
import com.agence.location.util.Montants;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Period;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ReservationServiceImpl implements ReservationService {

    private static final Set<StatutReservation> ACTIVES =
            Set.of(StatutReservation.CONFIRMEE, StatutReservation.EN_COURS);

    private static final int AGE_MINIMUM = 21;
    private static final int ANCIENNETE_PERMIS_STANDARD = 2;
    private static final int ANCIENNETE_PERMIS_SUV_UTILITAIRE = 3;

    private final ReservationRepository reservationRepository;
    private final VehiculeRepository vehiculeRepository;
    private final ClientRepository clientRepository;
    private final AgenceRepository agenceRepository;
    private final OptionRepository optionRepository;
    private final MaintenanceRepository maintenanceRepository;
    private final PaiementRepository paiementRepository;
    private final TarificationService tarificationService;
    private final NotificationService notificationService;
    private final ReservationMapper mapper;
    private final CurrentUser currentUser;

    // ------------------------------------------------------------------ simulation

    @Override
    public SimulationResponse simuler(CreateReservationRequest request) {
        tarificationService.validerPeriode(request.dateDebut(), request.dateFin());
        Vehicule vehicule = vehicule(request.vehiculeId());
        return tarificationService.calculer(vehicule.getCategorie(), request.dateDebut(), request.dateFin(),
                options(request.options()));
    }

    // ------------------------------------------------------------------ création

    @Override
    @Transactional
    public ReservationResponse creer(CreateReservationRequest request) {
        // R3 : durée 1 à 30 jours, pas de réservation dans le passé
        tarificationService.validerPeriode(request.dateDebut(), request.dateFin());

        Client client = clientPourReservation(request.clientId());
        Vehicule vehicule = vehicule(request.vehiculeId());
        Agence agenceDepart = agence(request.agenceDepartId());
        Agence agenceRetour = agence(request.agenceRetourId());

        verifierPerimetreAgent(agenceDepart);
        if (!vehicule.getAgence().getId().equals(agenceDepart.getId())) {
            throw new BusinessException("VEHICULE_AUTRE_AGENCE",
                    "Le véhicule n'est pas rattaché à l'agence de départ choisie.");
        }
        if (vehicule.getStatut() == StatutVehicule.HORS_SERVICE) {
            throw new BusinessException("VEHICULE_HORS_SERVICE", "Ce véhicule est hors service.");
        }

        verifierConducteur(client, vehicule, request.dateDebut().toLocalDate());   // R2
        verifierDisponibilite(vehicule.getId(), request.dateDebut(), request.dateFin(), null); // R1

        List<OptionChoisie> choix = options(request.options());
        SimulationResponse prix = tarificationService.calculer(vehicule.getCategorie(),
                request.dateDebut(), request.dateFin(), choix);                      // R4

        Reservation reservation = Reservation.builder()
                .client(client)
                .vehicule(vehicule)
                .agenceDepart(agenceDepart)
                .agenceRetour(agenceRetour)
                .dateDebut(request.dateDebut())
                .dateFin(request.dateFin())
                .statut(StatutReservation.EN_ATTENTE)
                .montantEstime(prix.total())
                .build();
        for (OptionChoisie c : choix) {
            reservation.addLigneOption(LigneOption.builder()
                    .option(c.option())
                    .quantite(c.quantite())
                    .prixUnitaire(c.option().getPrixParJour())
                    .build());
        }
        reservation = reservationRepository.save(reservation);
        notificationService.notifierConfirmation(reservation);
        return mapper.toResponse(reservation);
    }

    // ------------------------------------------------------------------ lecture

    @Override
    public ReservationResponse trouver(Long id) {
        return mapper.toResponse(reservationRepository.findWithDetailsById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Réservation", id)));
    }

    @Override
    public Page<ReservationResumeResponse> rechercher(Long clientId, Long vehiculeId, StatutReservation statut,
                                                      LocalDate du, LocalDate au, Long agenceId,
                                                      Pageable pageable) {
        // Le périmètre est imposé par le rôle : un client ne voit que ses réservations,
        // un agent que celles de son agence.
        Long clientEffectif = clientId;
        Long agenceEffective = agenceId;
        if (!currentUser.hasRole(RoleNom.ADMIN) && !currentUser.hasRole(RoleNom.GESTIONNAIRE_FLOTTE)) {
            if (currentUser.hasRole(RoleNom.AGENT)) {
                agenceEffective = currentUser.agenceId()
                        .orElseThrow(() -> new AccessDeniedException("Agent sans agence"));
            } else {
                clientEffectif = currentUser.clientId()
                        .orElseThrow(() -> new AccessDeniedException("Aucun profil client associé"));
            }
        }
        Specification<Reservation> spec = Specification
                .where(ReservationSpecifications.clientId(clientEffectif))
                .and(ReservationSpecifications.vehiculeId(vehiculeId))
                .and(ReservationSpecifications.statut(statut))
                .and(ReservationSpecifications.du(du))
                .and(ReservationSpecifications.au(au))
                .and(ReservationSpecifications.agence(agenceEffective));
        return reservationRepository.findAll(spec, pageable).map(mapper::toResume);
    }

    // ------------------------------------------------------------------ annulation (R5, R6)

    @Override
    @Transactional
    public AnnulationResponse annuler(Long id) {
        Reservation reservation = reservationRepository.findWithDetailsById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Réservation", id));
        if (reservation.getStatut() != StatutReservation.EN_ATTENTE
                && reservation.getStatut() != StatutReservation.CONFIRMEE) {
            throw new TransitionInvalideException(reservation.getStatut(), StatutReservation.ANNULEE);
        }

        BigDecimal acompteVerse = Montants.arrondir(
                paiementRepository.totalParType(id, TypePaiement.ACOMPTE));
        BigDecimal rembourse = BigDecimal.ZERO;

        if (acompteVerse.signum() > 0) {
            rembourse = Montants.arrondir(acompteVerse.multiply(tauxRemboursement(reservation.getDateDebut())));
            if (rembourse.signum() > 0) {
                paiementRepository.save(Paiement.builder()
                        .reservation(reservation)
                        .montant(rembourse)
                        .type(TypePaiement.REMBOURSEMENT)
                        .mode(modeDuPremierAcompte(id))
                        .build());
            }
        }
        reservation.setStatut(StatutReservation.ANNULEE);
        return new AnnulationResponse(id, StatutReservation.ANNULEE, acompteVerse, rembourse,
                acompteVerse.subtract(rembourse));
    }

    /**
     * R6 : plus de 72 h avant le début : remboursement total ; entre 72 h et 24 h : 50 % ;
     * en dessous de 24 h (ou début dépassé) : aucun remboursement.
     */
    static BigDecimal tauxRemboursement(LocalDateTime debut) {
        long heures = Duration.between(LocalDateTime.now(), debut).toMinutes();
        if (heures > 72 * 60L) {
            return BigDecimal.ONE;
        }
        if (heures >= 24 * 60L) {
            return new BigDecimal("0.50");
        }
        return BigDecimal.ZERO;
    }

    private ModePaiement modeDuPremierAcompte(Long reservationId) {
        return paiementRepository.findByReservationIdOrderByDatePaiementAsc(reservationId).stream()
                .filter(p -> p.getType() == TypePaiement.ACOMPTE)
                .map(Paiement::getMode)
                .findFirst()
                .orElse(ModePaiement.VIREMENT);
    }

    // ------------------------------------------------------------------ règles R1, R2

    /** R1 : pas de chevauchement avec une réservation CONFIRMEE / EN_COURS ni une maintenance. */
    void verifierDisponibilite(Long vehiculeId, LocalDateTime debut, LocalDateTime fin, Long excludeId) {
        if (reservationRepository.existeChevauchement(vehiculeId, debut, fin, ACTIVES, excludeId)) {
            throw new BusinessException("VEHICULE_INDISPONIBLE",
                    "Le véhicule est déjà réservé sur tout ou partie de cette période.");
        }
        if (maintenanceRepository.existeChevauchement(vehiculeId, debut.toLocalDate(), fin.toLocalDate())) {
            throw new BusinessException("VEHICULE_EN_MAINTENANCE",
                    "Le véhicule est en maintenance sur tout ou partie de cette période.");
        }
    }

    /** R2 : 21 ans minimum ; permis de plus de 2 ans (3 ans pour SUV et UTILITAIRE). */
    private void verifierConducteur(Client client, Vehicule vehicule, LocalDate debut) {
        int age = Period.between(client.getDateNaissance(), debut).getYears();
        if (age < AGE_MINIMUM) {
            throw new BusinessException("CLIENT_TROP_JEUNE",
                    "Le client doit avoir au moins " + AGE_MINIMUM + " ans à la date de début de la location.");
        }
        CategorieType type = vehicule.getCategorie().getLibelle();
        int anciennete = (type == CategorieType.SUV || type == CategorieType.UTILITAIRE)
                ? ANCIENNETE_PERMIS_SUV_UTILITAIRE : ANCIENNETE_PERMIS_STANDARD;
        if (!client.getDatePermis().plusYears(anciennete).isBefore(debut)) {
            throw new BusinessException("PERMIS_TROP_RECENT",
                    "Le permis doit avoir plus de " + anciennete + " ans à la date de début de la location"
                            + " (catégorie " + type + ").");
        }
    }

    // ------------------------------------------------------------------ chargements

    private Client clientPourReservation(Long clientIdDemande) {
        boolean personnel = currentUser.hasRole(RoleNom.ADMIN) || currentUser.hasRole(RoleNom.AGENT);
        Long clientId;
        if (personnel) {
            if (clientIdDemande == null) {
                throw new BusinessException("CLIENT_OBLIGATOIRE", "Le client est obligatoire.");
            }
            clientId = clientIdDemande;
        } else {
            // Un client réserve toujours pour lui-même, quel que soit le clientId transmis
            clientId = currentUser.clientId()
                    .orElseThrow(() -> new AccessDeniedException("Aucun profil client associé à ce compte"));
        }
        return clientRepository.findByIdAndSupprimeFalse(clientId)
                .orElseThrow(() -> new ResourceNotFoundException("Client", clientId));
    }

    private void verifierPerimetreAgent(Agence agenceDepart) {
        if (currentUser.hasRole(RoleNom.AGENT) && !currentUser.hasRole(RoleNom.ADMIN)) {
            Long agenceAgent = currentUser.agenceId()
                    .orElseThrow(() -> new AccessDeniedException("Agent sans agence"));
            if (!agenceAgent.equals(agenceDepart.getId())) {
                throw new AccessDeniedException("Un agent ne peut réserver que depuis son agence.");
            }
        }
    }

    private Vehicule vehicule(Long id) {
        return vehiculeRepository.findByIdAndSupprimeFalse(id)
                .orElseThrow(() -> new ResourceNotFoundException("Véhicule", id));
    }

    private Agence agence(Long id) {
        return agenceRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Agence", id));
    }

    private List<OptionChoisie> options(List<OptionReservationRequest> demandes) {
        List<OptionChoisie> choix = new ArrayList<>();
        if (demandes != null) {
            for (OptionReservationRequest d : demandes) {
                Option option = optionRepository.findById(d.optionId())
                        .orElseThrow(() -> new ResourceNotFoundException("Option", d.optionId()));
                choix.add(new OptionChoisie(option, d.quantite()));
            }
        }
        return choix;
    }
}
