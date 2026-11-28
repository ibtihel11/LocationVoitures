package com.agence.location.dto.request;

import com.agence.location.entities.enums.RoleNom;
import jakarta.validation.constraints.*;

import java.util.Set;

/**
 * Création d'un utilisateur par l'ADMIN. Pour le rôle AGENT, {@code nom}, {@code prenom}
 * et {@code agenceId} sont obligatoires (un Agent est lié à un Utilisateur 1..1).
 */
public record CreateUtilisateurRequest(
        @NotBlank @Size(min = 3, max = 60) String username,
        @NotBlank @Size(min = 8, max = 100) String password,
        @NotBlank @Email String email,
        @NotEmpty Set<RoleNom> roles,
        String nom,
        String prenom,
        Long agenceId) {
}
