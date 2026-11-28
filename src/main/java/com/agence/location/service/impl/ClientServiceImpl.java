package com.agence.location.service.impl;

import com.agence.location.dao.ClientRepository;
import com.agence.location.dao.ReservationRepository;
import com.agence.location.dto.request.ClientRequest;
import com.agence.location.dto.response.ClientResponse;
import com.agence.location.dto.response.ReservationResumeResponse;
import com.agence.location.entities.Client;
import com.agence.location.entities.enums.StatutReservation;
import com.agence.location.exception.BusinessException;
import com.agence.location.exception.ConflictException;
import com.agence.location.exception.ResourceNotFoundException;
import com.agence.location.mapper.ClientMapper;
import com.agence.location.mapper.ReservationMapper;
import com.agence.location.security.CurrentUser;
import com.agence.location.service.interfaces.ClientService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ClientServiceImpl implements ClientService {

    private static final Set<StatutReservation> ACTIVES = Set.of(
            StatutReservation.EN_ATTENTE, StatutReservation.CONFIRMEE, StatutReservation.EN_COURS);

    private final ClientRepository clientRepository;
    private final ReservationRepository reservationRepository;
    private final ClientMapper mapper;
    private final ReservationMapper reservationMapper;
    private final CurrentUser currentUser;

    @Override
    @Transactional
    public ClientResponse creer(ClientRequest request) {
        if (clientRepository.existsByNumeroPermis(request.numeroPermis())) {
            throw new ConflictException("Ce numéro de permis est déjà enregistré.");
        }
        if (clientRepository.existsByEmail(request.email())) {
            throw new ConflictException("Cette adresse e-mail est déjà utilisée.");
        }
        return mapper.toResponse(clientRepository.save(mapper.toEntity(request)));
    }

    @Override
    @Transactional
    public ClientResponse modifier(Long id, ClientRequest request) {
        Client client = charger(id);
        if (clientRepository.existsByNumeroPermisAndIdNot(request.numeroPermis(), id)) {
            throw new ConflictException("Ce numéro de permis est déjà enregistré.");
        }
        if (clientRepository.existsByEmailAndIdNot(request.email(), id)) {
            throw new ConflictException("Cette adresse e-mail est déjà utilisée.");
        }
        mapper.update(request, client);
        return mapper.toResponse(client);
    }

    @Override
    public ClientResponse trouver(Long id) {
        return mapper.toResponse(charger(id));
    }

    @Override
    public ClientResponse monProfil() {
        Long clientId = currentUser.clientId()
                .orElseThrow(() -> new ResourceNotFoundException("Profil client", currentUser.principal().getId()));
        return trouver(clientId);
    }

    @Override
    public Page<ClientResponse> lister(Pageable pageable) {
        return clientRepository.findAllBySupprimeFalse(pageable).map(mapper::toResponse);
    }

    /** R10 : suppression logique, l'historique de location est conservé. */
    @Override
    @Transactional
    public void supprimer(Long id) {
        Client client = charger(id);
        if (reservationRepository.existsByClientIdAndStatutIn(id, ACTIVES)) {
            throw new BusinessException("CLIENT_RESERVATIONS_ACTIVES",
                    "Suppression impossible : le client a des réservations en attente, confirmées ou en cours.");
        }
        client.setSupprime(true);
        if (client.getUtilisateur() != null) {
            client.getUtilisateur().setActif(false); // le compte ne peut plus se connecter
        }
    }

    @Override
    public List<ReservationResumeResponse> historique(Long clientId) {
        charger(clientId);
        return reservationRepository.findByClientIdOrderByDateDebutDesc(clientId).stream()
                .map(reservationMapper::toResume)
                .toList();
    }

    private Client charger(Long id) {
        return clientRepository.findByIdAndSupprimeFalse(id)
                .orElseThrow(() -> new ResourceNotFoundException("Client", id));
    }
}
