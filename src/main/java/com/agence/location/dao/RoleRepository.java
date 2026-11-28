package com.agence.location.dao;

import com.agence.location.entities.Role;
import com.agence.location.entities.enums.RoleNom;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface RoleRepository extends JpaRepository<Role, Long> {

    Optional<Role> findByNom(RoleNom nom);
}
