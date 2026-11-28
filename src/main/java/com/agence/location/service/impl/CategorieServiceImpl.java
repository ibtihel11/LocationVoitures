package com.agence.location.service.impl;

import com.agence.location.dao.CategorieRepository;
import com.agence.location.dto.request.CategorieRequest;
import com.agence.location.dto.response.CategorieResponse;
import com.agence.location.entities.Categorie;
import com.agence.location.exception.ConflictException;
import com.agence.location.exception.ResourceNotFoundException;
import com.agence.location.mapper.CategorieMapper;
import com.agence.location.service.interfaces.CategorieService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CategorieServiceImpl implements CategorieService {

    private final CategorieRepository repository;
    private final CategorieMapper mapper;

    @Override
    @Transactional
    public CategorieResponse creer(CategorieRequest request) {
        if (repository.existsByLibelle(request.libelle())) {
            throw new ConflictException("La catégorie " + request.libelle() + " existe déjà.");
        }
        return mapper.toResponse(repository.save(mapper.toEntity(request)));
    }

    @Override
    @Transactional
    public CategorieResponse modifier(Long id, CategorieRequest request) {
        Categorie categorie = charger(id);
        if (categorie.getLibelle() != request.libelle() && repository.existsByLibelle(request.libelle())) {
            throw new ConflictException("La catégorie " + request.libelle() + " existe déjà.");
        }
        mapper.update(request, categorie);
        return mapper.toResponse(categorie);
    }

    @Override
    public CategorieResponse trouver(Long id) {
        return mapper.toResponse(charger(id));
    }

    @Override
    public List<CategorieResponse> lister() {
        return repository.findAll().stream().map(mapper::toResponse).toList();
    }

    @Override
    @Transactional
    public void supprimer(Long id) {
        repository.delete(charger(id));
        repository.flush(); // une catégorie utilisée par des véhicules provoque un 409
    }

    private Categorie charger(Long id) {
        return repository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Catégorie", id));
    }
}
