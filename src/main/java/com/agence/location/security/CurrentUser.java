package com.agence.location.security;

import com.agence.location.dao.AgentRepository;
import com.agence.location.dao.ClientRepository;
import com.agence.location.entities.enums.RoleNom;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import java.util.Optional;

/** Accès à l'utilisateur authentifié, à son rôle, son agence (agent) et son profil client. */
@Component
@RequiredArgsConstructor
public class CurrentUser {

    private final AgentRepository agentRepository;
    private final ClientRepository clientRepository;

    public UserPrincipal principal() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !(auth.getPrincipal() instanceof UserPrincipal p)) {
            throw new AccessDeniedException("Utilisateur non authentifié");
        }
        return p;
    }

    public boolean hasRole(RoleNom role) {
        String authority = "ROLE_" + role.name();
        return principal().getAuthorities().stream().anyMatch(a -> authority.equals(a.getAuthority()));
    }

    /** Agence de l'agent connecté (vide si l'utilisateur n'est pas un agent). */
    public Optional<Long> agenceId() {
        return agentRepository.findByUtilisateurId(principal().getId())
                .map(a -> a.getAgence().getId());
    }

    /** Profil client de l'utilisateur connecté (vide si l'utilisateur n'est pas un client). */
    public Optional<Long> clientId() {
        return clientRepository.findByUtilisateurIdAndSupprimeFalse(principal().getId())
                .map(c -> c.getId());
    }
}
