package com.agence.location.controller;

import com.agence.location.dto.request.CreateUtilisateurRequest;
import com.agence.location.dto.response.UtilisateurResponse;
import com.agence.location.service.interfaces.UtilisateurService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/utilisateurs")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
@Tag(name = "Utilisateurs (ADMIN)")
public class UtilisateurController {

    private final UtilisateurService service;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Créer un utilisateur (agent, gestionnaire de flotte, admin...)")
    public UtilisateurResponse creer(@Valid @RequestBody CreateUtilisateurRequest request) {
        return service.creer(request);
    }

    @GetMapping
    @Operation(summary = "Lister les utilisateurs (paginé)")
    public Page<UtilisateurResponse> lister(Pageable pageable) {
        return service.lister(pageable);
    }

    @PatchMapping("/{id}/activation")
    @Operation(summary = "Activer ou désactiver un compte")
    public UtilisateurResponse activation(@PathVariable Long id, @RequestParam boolean actif) {
        return service.changerActivation(id, actif);
    }
}
