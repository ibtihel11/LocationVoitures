package com.agence.location.service.impl;

import com.agence.location.dao.OptionRepository;
import com.agence.location.dto.request.OptionRequest;
import com.agence.location.dto.response.OptionResponse;
import com.agence.location.entities.Option;
import com.agence.location.exception.ResourceNotFoundException;
import com.agence.location.mapper.OptionMapper;
import com.agence.location.service.interfaces.OptionService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class OptionServiceImpl implements OptionService {

    private final OptionRepository repository;
    private final OptionMapper mapper;

    @Override
    @Transactional
    public OptionResponse creer(OptionRequest request) {
        return mapper.toResponse(repository.save(mapper.toEntity(request)));
    }

    @Override
    @Transactional
    public OptionResponse modifier(Long id, OptionRequest request) {
        Option option = charger(id);
        mapper.update(request, option);
        return mapper.toResponse(option);
    }

    @Override
    public List<OptionResponse> lister() {
        return repository.findAll().stream().map(mapper::toResponse).toList();
    }

    @Override
    @Transactional
    public void supprimer(Long id) {
        repository.delete(charger(id));
        repository.flush(); // une option déjà réservée provoque un 409
    }

    private Option charger(Long id) {
        return repository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Option", id));
    }
}
