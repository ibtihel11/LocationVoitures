package com.agence.location.service.impl;

import com.agence.location.dao.AgenceRepository;
import com.agence.location.dao.CategorieRepository;
import com.agence.location.dao.ReservationRepository;
import com.agence.location.dao.VehiculeRepository;
import com.agence.location.dto.request.VehiculeRequest;
import com.agence.location.dto.response.VehiculeDisponibleResponse;
import com.agence.location.dto.response.VehiculeResponse;
import com.agence.location.entities.Agence;
import com.agence.location.entities.Categorie;
import com.agence.location.entities.Vehicule;
import com.agence.location.entities.enums.Carburant;
import com.agence.location.entities.enums.CategorieType;
import com.agence.location.entities.enums.StatutReservation;
import com.agence.location.entities.enums.StatutVehicule;
import com.agence.location.exception.BusinessException;
import com.agence.location.exception.ConflictException;
import com.agence.location.exception.ResourceNotFoundException;
import com.agence.location.mapper.VehiculeMapper;
import com.agence.location.service.interfaces.TarificationService;
import com.agence.location.service.interfaces.VehiculeService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class VehiculeServiceImpl implements VehiculeService {

    private static final Set<StatutReservation> ACTIVES =
            Set.of(StatutReservation.CONFIRMEE, StatutReservation.EN_COURS);

    private final VehiculeRepository vehiculeRepository;
    private final AgenceRepository agenceRepository;
    private final CategorieRepository categorieRepository;
    private final ReservationRepository reservationRepository;
    private final TarificationService tarificationService;
    private final VehiculeMapper mapper;

    @Override
    @Transactional
    public VehiculeResponse creer(VehiculeRequest request) {
        String immat = normaliser(request.immatriculation());
        if (vehiculeRepository.existsByImmatriculation(immat)) {
            throw new ConflictException("Immatriculation déjà enregistrée : " + immat);
        }
        Vehicule vehicule = mapper.toEntity(request);
        vehicule.setImmatriculation(immat);
        vehicule.setAgence(agence(request.agenceId()));
        vehicule.setCategorie(categorie(request.categorieId()));
        vehicule.setStatut(statutInitial(request.statut()));
        // Le seuil de révision (R8) se compte à partir du kilométrage d'entrée en flotte
        vehicule.setKmDerniereRevision(request.kilometrage());
        return mapper.toResponse(vehiculeRepository.save(vehicule));
    }

    @Override
    @Transactional
    public VehiculeResponse modifier(Long id, VehiculeRequest request) {
        Vehicule vehicule = charger(id);
        String immat = normaliser(request.immatriculation());
        if (vehiculeRepository.existsByImmatriculationAndIdNot(immat, id)) {
            throw new ConflictException("Immatriculation déjà enregistrée : " + immat);
        }
        if (request.statut() != null && request.statut() != vehicule.getStatut()) {
            if (vehicule.getStatut() == StatutVehicule.LOUE) {
                throw new BusinessException("VEHICULE_LOUE",
                        "Le statut d'un véhicule loué ne change qu'au retour du véhicule.");
            }
            vehicule.setStatut(statutInitial(request.statut()));
        }
        mapper.update(request, vehicule);
        vehicule.setImmatriculation(immat);
        vehicule.setAgence(agence(request.agenceId()));
        vehicule.setCategorie(categorie(request.categorieId()));
        return mapper.toResponse(vehicule);
    }

    @Override
    public VehiculeResponse trouver(Long id) {
        return mapper.toResponse(charger(id));
    }

    @Override
    public Page<VehiculeResponse> lister(Pageable pageable) {
        return vehiculeRepository.findAllBySupprimeFalse(pageable).map(mapper::toResponse);
    }

    /** R10 : suppression logique, l'historique est conservé. */
    @Override
    @Transactional
    public void supprimer(Long id) {
        Vehicule vehicule = charger(id);
        if (reservationRepository.existsByVehiculeIdAndStatutIn(id, ACTIVES)) {
            throw new BusinessException("VEHICULE_RESERVE",
                    "Suppression impossible : le véhicule a des réservations confirmées ou en cours.");
        }
        vehicule.setSupprime(true);
        vehicule.setStatut(StatutVehicule.HORS_SERVICE);
    }

    @Override
    public List<VehiculeDisponibleResponse> rechercherDisponibles(Long agenceId, LocalDate debut, LocalDate fin,
                                                                  CategorieType categorie, Carburant carburant,
                                                                  Integer nbPlaces) {
        var debutHeure = debut.atStartOfDay();
        var finHeure = fin.atStartOfDay();
        tarificationService.validerPeriode(debutHeure, finHeure);

        return vehiculeRepository
                .rechercherDisponibles(agenceId, debutHeure, finHeure, debut, fin, categorie, carburant, nbPlaces)
                .stream()
                .map(v -> {
                    var prix = tarificationService.calculer(v.getCategorie(), debutHeure, finHeure, List.of());
                    return new VehiculeDisponibleResponse(mapper.toResponse(v), prix.nbJours(), prix.total());
                })
                .toList();
    }

    private Vehicule charger(Long id) {
        return vehiculeRepository.findByIdAndSupprimeFalse(id)
                .orElseThrow(() -> new ResourceNotFoundException("Véhicule", id));
    }

    private Agence agence(Long id) {
        return agenceRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Agence", id));
    }

    private Categorie categorie(Long id) {
        return categorieRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Catégorie", id));
    }

    private StatutVehicule statutInitial(StatutVehicule demande) {
        if (demande == null) {
            return StatutVehicule.DISPONIBLE;
        }
        if (demande == StatutVehicule.LOUE) {
            throw new BusinessException("STATUT_INVALIDE",
                    "Le statut LOUE est attribué automatiquement lors de la remise du véhicule.");
        }
        return demande;
    }

    private String normaliser(String immatriculation) {
        return immatriculation.trim().toUpperCase();
    }
}
