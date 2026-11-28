package com.agence.location.entities;

import com.agence.location.entities.enums.StatutReservation;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "reservations", indexes = {
        @Index(name = "idx_resa_vehicule_dates", columnList = "vehicule_id,date_debut,date_fin"),
        @Index(name = "idx_resa_statut", columnList = "statut")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Reservation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private LocalDateTime dateDebut;

    @Column(nullable = false)
    private LocalDateTime dateFin;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Builder.Default
    private StatutReservation statut = StatutReservation.EN_ATTENTE;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal montantEstime;

    @Column(nullable = false)
    @Builder.Default
    private LocalDateTime dateCreation = LocalDateTime.now();

    /** Pour les rappels @Scheduled : évite les doublons d'envoi. */
    @Builder.Default
    private boolean rappelDepartEnvoye = false;

    @Builder.Default
    private boolean rappelRetourEnvoye = false;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "client_id")
    private Client client;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "vehicule_id")
    private Vehicule vehicule;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "agence_depart_id")
    private Agence agenceDepart;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "agence_retour_id")
    private Agence agenceRetour;

    @OneToMany(mappedBy = "reservation", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<LigneOption> lignesOptions = new ArrayList<>();

    @OneToMany(mappedBy = "reservation")
    @Builder.Default
    private List<Paiement> paiements = new ArrayList<>();

    @OneToOne(mappedBy = "reservation", fetch = FetchType.LAZY)
    private Contrat contrat;

    public void addLigneOption(LigneOption ligne) {
        ligne.setReservation(this);
        lignesOptions.add(ligne);
    }
}
