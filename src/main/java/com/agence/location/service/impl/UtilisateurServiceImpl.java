package com.agence.location.service.impl;

import com.agence.location.dao.AgenceRepository;
import com.agence.location.dao.AgentRepository;
import com.agence.location.dao.RoleRepository;
import com.agence.location.dao.UtilisateurRepository;
import com.agence.location.dto.request.CreateUtilisateurRequest;
import com.agence.location.dto.response.UtilisateurResponse;
import com.agence.location.entities.Agence;
import com.agence.location.entities.Agent;
import com.agence.location.entities.Role;
import com.agence.location.entities.Utilisateur;
import com.agence.location.entities.enums.RoleNom;
import com.agence.location.exception.BusinessException;
import com.agence.location.exception.ConflictException;
import com.agence.location.exception.ResourceNotFoundException;
import com.agence.location.mapper.UtilisateurMapper;
import com.agence.location.service.interfaces.UtilisateurService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.Set;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class UtilisateurServiceImpl implements UtilisateurService {

    private final UtilisateurRepository utilisateurRepository;
    private final RoleRepository roleRepository;
    private final AgentRepository agentRepository;
    private final AgenceRepository agenceRepository;
    private final PasswordEncoder passwordEncoder;
    private final UtilisateurMapper mapper;

    @Override
    @Transactional
    public UtilisateurResponse creer(CreateUtilisateurRequest r) {
        if (utilisateurRepository.existsByUsername(r.username())) {
            throw new ConflictException("Ce nom d'utilisateur est déjà utilisé.");
        }
        if (utilisateurRepository.existsByEmail(r.email())) {
            throw new ConflictException("Cette adresse e-mail est déjà utilisée.");
        }

        Set<Role> roles = new HashSet<>();
        for (RoleNom nom : r.roles()) {
            roles.add(roleRepository.findByNom(nom)
                    .orElseThrow(() -> new ResourceNotFoundException("Rôle", nom)));
        }

        boolean agent = r.roles().contains(RoleNom.AGENT);
        Agence agence = null;
        if (agent) {
            if (r.nom() == null || r.nom().isBlank() || r.prenom() == null || r.prenom().isBlank()
                    || r.agenceId() == null) {
                throw new BusinessException("AGENT_INCOMPLET",
                        "Un agent nécessite un nom, un prénom et une agence.");
            }
            agence = agenceRepository.findById(r.agenceId())
                    .orElseThrow(() -> new ResourceNotFoundException("Agence", r.agenceId()));
        }

        Utilisateur utilisateur = utilisateurRepository.save(Utilisateur.builder()
                .username(r.username())
                .password(passwordEncoder.encode(r.password()))
                .email(r.email())
                .actif(true)
                .roles(roles)
                .build());

        if (agent) {
            agentRepository.save(Agent.builder()
                    .nom(r.nom())
                    .prenom(r.prenom())
                    .utilisateur(utilisateur)
                    .agence(agence)
                    .build());
        }
        return mapper.toResponse(utilisateur);
    }

    @Override
    public Page<UtilisateurResponse> lister(Pageable pageable) {
        return utilisateurRepository.findAll(pageable).map(mapper::toResponse);
    }

    @Override
    @Transactional
    public UtilisateurResponse changerActivation(Long id, boolean actif) {
        Utilisateur u = utilisateurRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Utilisateur", id));
        u.setActif(actif);
        return mapper.toResponse(u);
    }
}
