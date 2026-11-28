package com.agence.location.controller;

import com.agence.location.dto.request.ClientRequest;
import com.agence.location.dto.response.ClientResponse;
import com.agence.location.dto.response.ReservationResumeResponse;
import com.agence.location.service.interfaces.ClientService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/clients")
@RequiredArgsConstructor
@Tag(name = "Clients")
public class ClientController {

    private final ClientService service;

    @GetMapping("/me")
    @PreAuthorize("hasRole('CLIENT')")
    @Operation(summary = "Profil du client connecté")
    public ClientResponse monProfil() {
        return service.monProfil();
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN','AGENT')")
    public Page<ClientResponse> lister(Pageable pageable) {
        return service.lister(pageable);
    }

    @GetMapping("/{id}")
    @PreAuthorize("@ownership.canAccessClient(#id)")
    public ClientResponse trouver(@PathVariable Long id) {
        return service.trouver(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('ADMIN','AGENT')")
    public ClientResponse creer(@Valid @RequestBody ClientRequest request) {
        return service.creer(request);
    }

    @PutMapping("/{id}")
    @PreAuthorize("@ownership.canAccessClient(#id)")
    public ClientResponse modifier(@PathVariable Long id, @Valid @RequestBody ClientRequest request) {
        return service.modifier(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasAnyRole('ADMIN','AGENT')")
    @Operation(summary = "Suppression logique d'un client (R10)")
    public void supprimer(@PathVariable Long id) {
        service.supprimer(id);
    }

    @GetMapping("/{id}/historique")
    @PreAuthorize("@ownership.canAccessClient(#id)")
    @Operation(summary = "Historique complet de location d'un client")
    public List<ReservationResumeResponse> historique(@PathVariable Long id) {
        return service.historique(id);
    }
}
