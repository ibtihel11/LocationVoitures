package com.agence.location.service.interfaces;

import com.agence.location.dto.request.VehiculeRequest;
import com.agence.location.dto.response.VehiculeDisponibleResponse;
import com.agence.location.dto.response.VehiculeResponse;
import com.agence.location.entities.enums.Carburant;
import com.agence.location.entities.enums.CategorieType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;
import java.util.List;

public interface VehiculeService {

    VehiculeResponse creer(VehiculeRequest request);

    VehiculeResponse modifier(Long id, VehiculeRequest request);

    VehiculeResponse trouver(Long id);

    Page<VehiculeResponse> lister(Pageable pageable);

    /** R10 : suppression logique. */
    void supprimer(Long id);

    /** Recherche des véhicules disponibles sur la période, avec le prix calculé pour chacun. */
    List<VehiculeDisponibleResponse> rechercherDisponibles(Long agenceId, LocalDate debut, LocalDate fin,
                                                           CategorieType categorie, Carburant carburant,
                                                           Integer nbPlaces);
}
