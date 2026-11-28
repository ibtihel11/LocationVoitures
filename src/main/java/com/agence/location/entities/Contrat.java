package com.agence.location.entities;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "contrats")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Contrat {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private LocalDateTime dateRemise;

    private LocalDateTime dateRetourEffective;

    @Column(nullable = false)
    private Integer kmDepart;

    private Integer kmRetour;

    /** Niveau de carburant en pourcentage (0 à 100). */
    private Integer niveauCarburantDepart;

    private Integer niveauCarburantRetour;

    @Column(length = 1000)
    private String observations;

    /** Détail des frais calculés au retour. */
    @Column(precision = 10, scale = 2)
    private BigDecimal montantPenalite;

    @Column(precision = 10, scale = 2)
    private BigDecimal montantKmSupplementaire;

    @Column(precision = 10, scale = 2)
    private BigDecimal fraisTransfert;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "reservation_id", unique = true)
    private Reservation reservation;
}
