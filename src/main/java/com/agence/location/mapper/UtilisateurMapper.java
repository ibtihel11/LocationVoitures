package com.agence.location.mapper;

import com.agence.location.dto.response.UtilisateurResponse;
import com.agence.location.entities.Role;
import com.agence.location.entities.Utilisateur;
import com.agence.location.entities.enums.RoleNom;
import org.mapstruct.Mapper;

import java.util.Set;
import java.util.stream.Collectors;

@Mapper(componentModel = "spring")
public interface UtilisateurMapper {

    UtilisateurResponse toResponse(Utilisateur utilisateur);

    default Set<RoleNom> mapRoles(Set<Role> roles) {
        if (roles == null) {
            return Set.of();
        }
        return roles.stream().map(Role::getNom).collect(Collectors.toSet());
    }
}
