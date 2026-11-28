package com.agence.location.service.impl;

import com.agence.location.dao.CategorieRepository;
import com.agence.location.dao.TarifSaisonnierRepository;
import com.agence.location.dto.request.TarifSaisonnierRequest;
import com.agence.location.dto.response.TarifSaisonnierResponse;
import com.agence.location.entities.Categorie;
import com.agence.location.entities.TarifSaisonnier;
import com.agence.location.exception.BusinessException;
import com.agence.location.exception.ResourceNotFoundException;
import com.agence.location.mapper.TarifSaisonnierMapper;
import com.agence.location.service.interfaces.TarifSaisonnierService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class TarifSaisonnierServiceImpl implements TarifSaisonnierService {

    private final TarifSaisonnierRepository repository;
    private final CategorieRepository categorieRepository;
    private final TarifSaisonnierMapper mapper;

    @Override
    @Transactional
    public TarifSaisonnierResponse creer(TarifSaisonnierRequest request) {
        TarifSaisonnier tarif = mapper.toEntity(request);
        appliquer(tarif, request);
        return mapper.toResponse(repository.save(tarif));
    }

    @Override
    @Transactional
    public TarifSaisonnierResponse modifier(Long id, TarifSaisonnierRequest request) {
        TarifSaisonnier tarif = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Tarif saisonnier", id));
        mapper.update(request, tarif);
        appliquer(tarif, request);
        return mapper.toResponse(tarif);
    }

    @Override
    public List<TarifSaisonnierResponse> lister() {
        return repository.findAll().stream().map(mapper::toResponse).toList();
    }

    @Override
    @Transactional
    public void supprimer(Long id) {
        TarifSaisonnier tarif = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Tarif saisonnier", id));
        repository.delete(tarif);
    }

    private void appliquer(TarifSaisonnier tarif, TarifSaisonnierRequest request) {
        if (request.dateFin().isBefore(request.dateDebut())) {
            throw new BusinessException("PERIODE_INVALIDE",
                    "La date de fin du tarif doit être postérieure ou égale à sa date de début.");
        }
        if (request.categorieId() == null) {
            tarif.setCategorie(null);
        } else {
            Categorie categorie = categorieRepository.findById(request.categorieId())
                    .orElseThrow(() -> new ResourceNotFoundException("Catégorie", request.categorieId()));
            tarif.setCategorie(categorie);
        }
    }
}
