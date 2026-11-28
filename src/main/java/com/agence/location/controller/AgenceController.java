package com.agence.location.controller;

import com.agence.location.dto.request.AgenceRequest;
import com.agence.location.dto.response.AgenceResponse;
import com.agence.location.service.interfaces.AgenceService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/agences")
@RequiredArgsConstructor
@Tag(name = "Agences")
public class AgenceController {

    private final AgenceService service;

    /** Lecture ouverte à tout utilisateur connecté (le client choisit son agence de départ). */
    @GetMapping
    public List<AgenceResponse> lister() {
        return service.lister();
    }

    @GetMapping("/{id}")
    public AgenceResponse trouver(@PathVariable Long id) {
        return service.trouver(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('ADMIN')")
    public AgenceResponse creer(@Valid @RequestBody AgenceRequest request) {
        return service.creer(request);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public AgenceResponse modifier(@PathVariable Long id, @Valid @RequestBody AgenceRequest request) {
        return service.modifier(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('ADMIN')")
    public void supprimer(@PathVariable Long id) {
        service.supprimer(id);
    }
}
