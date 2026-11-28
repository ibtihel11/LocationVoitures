package com.agence.location.entities;

import com.agence.location.entities.enums.TypeMaintenance;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "maintenances")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Maintenance {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TypeMaintenance type;

    @Column(nullable = false)
    private LocalDate dateDebut;

    /** Null tant que la maintenance est en cours. */
    private LocalDate dateFin;

    @Column(precision = 10, scale = 2)
    private BigDecimal cout;

    @Column(length = 1000)
    private String description;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "vehicule_id")
    private Vehicule vehicule;
}
