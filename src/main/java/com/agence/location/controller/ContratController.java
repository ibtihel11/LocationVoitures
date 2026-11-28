package com.agence.location.controller;

import com.agence.location.dto.request.CreateContratRequest;
import com.agence.location.dto.request.RetourRequest;
import com.agence.location.dto.response.ContratResponse;
import com.agence.location.dto.response.RetourResponse;
import com.agence.location.service.interfaces.ContratService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
@Tag(name = "Contrats (remise et retour)")
public class ContratController {

    private final ContratService service;

    @PostMapping("/reservations/{id}/contrat")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("@ownership.canHandleVehicle(#id)")
    @Operation(summary = "Remise du véhicule : crée le contrat, réservation CONFIRMEE -> EN_COURS (R5)")
    public ContratResponse remise(@PathVariable Long id,
                                  @Valid @RequestBody(required = false) CreateContratRequest request) {
        return service.remettreVehicule(id, request);
    }

    @PostMapping("/contrats/{id}/retour")
    @PreAuthorize("@ownership.canHandleContrat(#id)")
    @Operation(summary = "Retour du véhicule : pénalités, km supplémentaires, transfert, révision (R5, R7, R8, R9)")
    public RetourResponse retour(@PathVariable Long id, @Valid @RequestBody RetourRequest request) {
        return service.retournerVehicule(id, request);
    }

    @GetMapping("/contrats/{id}")
    @PreAuthorize("@ownership.canReadContrat(#id)")
    public ContratResponse trouver(@PathVariable Long id) {
        return service.trouver(id);
    }
}
