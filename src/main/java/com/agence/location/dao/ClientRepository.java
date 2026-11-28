package com.agence.location.dao;

import com.agence.location.entities.Client;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ClientRepository extends JpaRepository<Client, Long> {

    Optional<Client> findByIdAndSupprimeFalse(Long id);

    Optional<Client> findByUtilisateurIdAndSupprimeFalse(Long utilisateurId);

    Page<Client> findAllBySupprimeFalse(Pageable pageable);

    /** Contrôle de propriété : ce profil client est lié à cet utilisateur. */
    boolean existsByIdAndUtilisateurId(Long id, Long utilisateurId);

    boolean existsByNumeroPermis(String numeroPermis);

    boolean existsByNumeroPermisAndIdNot(String numeroPermis, Long id);

    boolean existsByEmail(String email);

    boolean existsByEmailAndIdNot(String email, Long id);
}
