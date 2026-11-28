package com.agence.location.controller;

import com.agence.location.dto.request.TarifSaisonnierRequest;
import com.agence.location.dto.response.TarifSaisonnierResponse;
import com.agence.location.service.interfaces.TarifSaisonnierService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/tarifs")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
@Tag(name = "Tarifs saisonniers (ADMIN)")
public class TarifSaisonnierController {

    private final TarifSaisonnierService service;

    @GetMapping
    public List<TarifSaisonnierResponse> lister() {
        return service.lister();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public TarifSaisonnierResponse creer(@Valid @RequestBody TarifSaisonnierRequest request) {
        return service.creer(request);
    }

    @PutMapping("/{id}")
    public TarifSaisonnierResponse modifier(@PathVariable Long id,
                                            @Valid @RequestBody TarifSaisonnierRequest request) {
        return service.modifier(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void supprimer(@PathVariable Long id) {
        service.supprimer(id);
    }
}
