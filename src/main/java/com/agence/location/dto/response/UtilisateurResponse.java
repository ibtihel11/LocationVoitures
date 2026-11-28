package com.agence.location.dto.response;

import com.agence.location.entities.enums.RoleNom;

import java.util.Set;

public record UtilisateurResponse(
        Long id,
        String username,
        String email,
        boolean actif,
        Set<RoleNom> roles) {
}
