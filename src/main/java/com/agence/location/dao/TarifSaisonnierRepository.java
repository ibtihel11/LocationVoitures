package com.agence.location.dao;

import com.agence.location.entities.TarifSaisonnier;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface TarifSaisonnierRepository extends JpaRepository<TarifSaisonnier, Long> {

    @EntityGraph(attributePaths = {"categorie"})
    @Query("""
            select t from TarifSaisonnier t
            where t.dateDebut <= :fin and t.dateFin >= :debut
              and (t.categorie is null or t.categorie.id = :categorieId)
            order by t.dateDebut
            """)
    List<TarifSaisonnier> findApplicables(@Param("debut") LocalDate debut,
                                          @Param("fin") LocalDate fin,
                                          @Param("categorieId") Long categorieId);

    @Override
    @EntityGraph(attributePaths = {"categorie"})
    List<TarifSaisonnier> findAll();
}
