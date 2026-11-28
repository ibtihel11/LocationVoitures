package com.agence.location.entities;

import com.agence.location.entities.enums.BoiteVitesse;
import com.agence.location.entities.enums.Carburant;
import com.agence.location.entities.enums.StatutVehicule;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "vehicules")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Vehicule {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 20)
    private String immatriculation;

    @Column(nullable = false)
    private String marque;

    @Column(nullable = false)
    private String modele;

    private Integer annee;

    @Column(nullable = false)
    @Builder.Default
    private Integer kilometrage = 0;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Carburant carburant;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private BoiteVitesse boiteVitesse;

    @Column(nullable = false)
    private Integer nbPlaces;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Builder.Default
    private StatutVehicule statut = StatutVehicule.DISPONIBLE;

    /** Kilométrage de la dernière révision (sert au seuil R8). */
    @Column(nullable = false)
    @Builder.Default
    private Integer kmDerniereRevision = 0;

    /** R10 : suppression logique. */
    @Column(nullable = false)
    @Builder.Default
    private boolean supprime = false;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "agence_id")
    private Agence agence;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "categorie_id")
    private Categorie categorie;
}
