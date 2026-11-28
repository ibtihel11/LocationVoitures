package com.agence.location.entities;

import com.agence.location.entities.enums.CategorieType;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;

@Entity
@Table(name = "categories")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Categorie {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, unique = true, length = 30)
    private CategorieType libelle;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal prixJournalier;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal caution;
}
