package com.agence.location.controller;

import com.agence.location.dto.response.StatistiquesResponse;
import com.agence.location.service.interfaces.StatistiquesService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/statistiques")
@RequiredArgsConstructor
@Tag(name = "Statistiques")
public class StatistiquesController {

    private final StatistiquesService service;

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN','GESTIONNAIRE_FLOTTE')")
    @Operation(summary = "Statistiques (ADMIN : tout ; GESTIONNAIRE_FLOTTE : flotte uniquement)")
    public StatistiquesResponse statistiques() {
        return service.calculer();
    }
}
