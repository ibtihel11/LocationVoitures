package com.agence.location.controller;

import com.agence.location.dto.request.CreateReservationRequest;
import com.agence.location.dto.response.AnnulationResponse;
import com.agence.location.dto.response.PaiementResponse;
import com.agence.location.dto.response.ReservationResponse;
import com.agence.location.dto.response.ReservationResumeResponse;
import com.agence.location.dto.response.SimulationResponse;
import com.agence.location.entities.enums.StatutReservation;
import com.agence.location.service.interfaces.PaiementService;
import com.agence.location.service.interfaces.ReservationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/v1/reservations")
@RequiredArgsConstructor
@Tag(name = "Réservations")
public class ReservationController {

    private final ReservationService reservationService;
    private final PaiementService paiementService;

    @PostMapping("/simulation")
    @PreAuthorize("hasAnyRole('ADMIN','AGENT','CLIENT')")
    @Operation(summary = "Calcul du prix (R4) sans enregistrer la réservation")
    public SimulationResponse simuler(@Valid @RequestBody CreateReservationRequest request) {
        return reservationService.simuler(request);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('ADMIN','AGENT','CLIENT')")
    @Operation(summary = "Créer une réservation (statut EN_ATTENTE) et envoyer l'e-mail de confirmation",
            description = "Règles R1 (disponibilité), R2 (âge / permis), R3 (durée), R4 (tarification).")
    public ReservationResponse creer(@Valid @RequestBody CreateReservationRequest request) {
        return reservationService.creer(request);
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN','GESTIONNAIRE_FLOTTE','AGENT','CLIENT')")
    @Operation(summary = "Recherche multicritères paginée",
            description = "Exemple : /api/v1/reservations?clientId=&statut=&du=&au=&page=0&size=10&sort=dateDebut,desc. "
                    + "Un client ne voit que ses réservations, un agent que celles de son agence.")
    public Page<ReservationResumeResponse> rechercher(
            @RequestParam(required = false) Long clientId,
            @RequestParam(required = false) Long vehiculeId,
            @RequestParam(required = false) StatutReservation statut,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate du,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate au,
            @RequestParam(required = false) Long agenceId,
            @PageableDefault(size = 10, sort = "dateDebut", direction = Sort.Direction.DESC) Pageable pageable) {
        return reservationService.rechercher(clientId, vehiculeId, statut, du, au, agenceId, pageable);
    }

    @GetMapping("/{id}")
    @PreAuthorize("@ownership.canReadReservation(#id)")
    public ReservationResponse trouver(@PathVariable Long id) {
        return reservationService.trouver(id);
    }

    @PatchMapping("/{id}/annulation")
    @PreAuthorize("@ownership.canActOnReservation(#id)")
    @Operation(summary = "Annuler une réservation (R6 : remboursement selon le délai)")
    public AnnulationResponse annuler(@PathVariable Long id) {
        return reservationService.annuler(id);
    }

    @GetMapping("/{id}/paiements")
    @PreAuthorize("@ownership.canReadPaiements(#id)")
    @Operation(summary = "Paiements d'une réservation")
    public List<PaiementResponse> paiements(@PathVariable Long id) {
        return paiementService.listerParReservation(id);
    }
}
