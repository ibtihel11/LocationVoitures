package com.agence.location.entities;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Majoration (coefficient &gt; 1) ou réduction (coefficient &lt; 1) appliquée aux catégories.
 * Si {@code categorie} est nulle, le tarif s'applique à toutes les catégories.
 */
@Entity
@Table(name = "tarifs_saisonniers")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TarifSaisonnier {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String nom;

    @Column(nullable = false)
    private LocalDate dateDebut;

    @Column(nullable = false)
    private LocalDate dateFin;

    @Column(nullable = false, precision = 5, scale = 2)
    private BigDecimal coefficient;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "categorie_id")
    private Categorie categorie;
}
