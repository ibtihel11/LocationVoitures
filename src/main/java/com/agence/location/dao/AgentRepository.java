package com.agence.location.dao;

import com.agence.location.entities.Agent;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface AgentRepository extends JpaRepository<Agent, Long> {

    @EntityGraph(attributePaths = {"agence"})
    Optional<Agent> findByUtilisateurId(Long utilisateurId);
}
