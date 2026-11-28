package com.agence.location.controller;

import com.agence.location.dto.request.MaintenanceRequest;
import com.agence.location.dto.request.VehiculeRequest;
import com.agence.location.dto.response.MaintenanceResponse;
import com.agence.location.dto.response.VehiculeDisponibleResponse;
import com.agence.location.dto.response.VehiculeResponse;
import com.agence.location.entities.enums.Carburant;
import com.agence.location.entities.enums.CategorieType;
import com.agence.location.service.interfaces.MaintenanceService;
import com.agence.location.service.interfaces.VehiculeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/v1/vehicules")
@RequiredArgsConstructor
@Validated
@Tag(name = "Véhicules et maintenance")
public class VehiculeController {

    private final VehiculeService vehiculeService;
    private final MaintenanceService maintenanceService;

    @GetMapping("/disponibles")
    @PreAuthorize("hasAnyRole('ADMIN','GESTIONNAIRE_FLOTTE','AGENT','CLIENT')")
    @Operation(summary = "Véhicules disponibles sur une période, avec le prix calculé pour chacun",
            description = "Exemple : /api/v1/vehicules/disponibles?agenceId=1&debut=2025-07-01&fin=2025-07-08&categorie=SUV")
    public List<VehiculeDisponibleResponse> disponibles(
            @RequestParam Long agenceId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate debut,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fin,
            @RequestParam(required = false) CategorieType categorie,
            @RequestParam(required = false) Carburant carburant,
            @RequestParam(required = false) @Min(1) Integer nbPlaces) {
        return vehiculeService.rechercherDisponibles(agenceId, debut, fin, categorie, carburant, nbPlaces);
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN','GESTIONNAIRE_FLOTTE','AGENT')")
    @Operation(summary = "Lister les véhicules (paginé)")
    public Page<VehiculeResponse> lister(Pageable pageable) {
        return vehiculeService.lister(pageable);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','GESTIONNAIRE_FLOTTE','AGENT')")
    public VehiculeResponse trouver(@PathVariable Long id) {
        return vehiculeService.trouver(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('ADMIN','GESTIONNAIRE_FLOTTE')")
    public VehiculeResponse creer(@Valid @RequestBody VehiculeRequest request) {
        return vehiculeService.creer(request);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','GESTIONNAIRE_FLOTTE')")
    public VehiculeResponse modifier(@PathVariable Long id, @Valid @RequestBody VehiculeRequest request) {
        return vehiculeService.modifier(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasAnyRole('ADMIN','GESTIONNAIRE_FLOTTE')")
    @Operation(summary = "Suppression logique d'un véhicule (R10)")
    public void supprimer(@PathVariable Long id) {
        vehiculeService.supprimer(id);
    }

    // ---- maintenance

    @GetMapping("/{id}/maintenances")
    @PreAuthorize("hasAnyRole('ADMIN','GESTIONNAIRE_FLOTTE','AGENT')")
    @Operation(summary = "Historique de maintenance d'un véhicule")
    public List<MaintenanceResponse> historiqueMaintenance(@PathVariable Long id) {
        return maintenanceService.historique(id);
    }

    @PostMapping("/{id}/maintenances")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('ADMIN','GESTIONNAIRE_FLOTTE')")
    @Operation(summary = "Planifier une maintenance")
    public MaintenanceResponse planifier(@PathVariable Long id, @Valid @RequestBody MaintenanceRequest request) {
        return maintenanceService.planifier(id, request);
    }

    @PatchMapping("/maintenances/{maintenanceId}/fin")
    @PreAuthorize("hasAnyRole('ADMIN','GESTIONNAIRE_FLOTTE')")
    @Operation(summary = "Terminer une maintenance (le véhicule redevient disponible)")
    public MaintenanceResponse terminer(@PathVariable Long maintenanceId,
                                        @RequestParam(required = false)
                                        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateFin) {
        return maintenanceService.terminer(maintenanceId, dateFin);
    }
}
