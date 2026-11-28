package com.agence.location.controller;

import com.agence.location.dto.request.PaiementRequest;
import com.agence.location.dto.response.PaiementResponse;
import com.agence.location.service.interfaces.PaiementService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/paiements")
@RequiredArgsConstructor
@Tag(name = "Paiements")
public class PaiementController {

    private final PaiementService service;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("@ownership.canRegisterPaiement(#request.reservationId())")
    @Operation(summary = "Enregistrer un paiement",
            description = "Un acompte couvrant 30 % du montant confirme la réservation (R5).")
    public PaiementResponse enregistrer(@Valid @RequestBody PaiementRequest request) {
        return service.enregistrer(request);
    }
}
