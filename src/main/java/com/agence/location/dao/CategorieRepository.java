package com.agence.location.dao;

import com.agence.location.entities.Categorie;
import com.agence.location.entities.enums.CategorieType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CategorieRepository extends JpaRepository<Categorie, Long> {

    Optional<Categorie> findByLibelle(CategorieType libelle);

    boolean existsByLibelle(CategorieType libelle);
}
