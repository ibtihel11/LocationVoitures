package com.agence.location.service.impl;

import com.agence.location.dao.AgenceRepository;
import com.agence.location.dto.request.AgenceRequest;
import com.agence.location.dto.response.AgenceResponse;
import com.agence.location.entities.Agence;
import com.agence.location.exception.ResourceNotFoundException;
import com.agence.location.mapper.AgenceMapper;
import com.agence.location.service.interfaces.AgenceService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AgenceServiceImpl implements AgenceService {

    private final AgenceRepository repository;
    private final AgenceMapper mapper;

    @Override
    @Transactional
    public AgenceResponse creer(AgenceRequest request) {
        return mapper.toResponse(repository.save(mapper.toEntity(request)));
    }

    @Override
    @Transactional
    public AgenceResponse modifier(Long id, AgenceRequest request) {
        Agence agence = charger(id);
        mapper.update(request, agence);
        return mapper.toResponse(agence);
    }

    @Override
    public AgenceResponse trouver(Long id) {
        return mapper.toResponse(charger(id));
    }

    @Override
    public List<AgenceResponse> lister() {
        return repository.findAll().stream().map(mapper::toResponse).toList();
    }

    @Override
    @Transactional
    public void supprimer(Long id) {
        repository.delete(charger(id));
        repository.flush(); // une agence référencée provoque un 409 (contrainte d'intégrité)
    }

    private Agence charger(Long id) {
        return repository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Agence", id));
    }
}
