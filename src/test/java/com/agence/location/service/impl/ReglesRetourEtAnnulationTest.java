package com.agence.location.service.impl;

import com.agence.location.entities.Reservation;
import com.agence.location.entities.Vehicule;
import com.agence.location.service.interfaces.TarificationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

/** R6 (annulation), R7 (retard, kilométrage) et R8 (seuil de révision). */
class ReglesRetourEtAnnulationTest {

    private ContratServiceImpl contratService;
    private TarificationService tarification;

    @BeforeEach
    void setUp() {
        tarification = Mockito.mock(TarificationService.class);
        contratService = new ContratServiceImpl(null, null, null, null, tarification, null);
        ReflectionTestUtils.setField(contratService, "kmInclusParJour", 200);
        ReflectionTestUtils.setField(contratService, "prixKmSupplementaire", new BigDecimal("0.20"));
        ReflectionTestUtils.setField(contratService, "seuilRevisionKm", 15000);
        ReflectionTestUtils.setField(contratService, "fraisTransfert", new BigDecimal("50.00"));
    }

    // ---------------------------------------------------------------- R6

    @Test
    void annulationPlusDe72hRembourseToutL_acompte() {
        assertThat(ReservationServiceImpl.tauxRemboursement(LocalDateTime.now().plusHours(100)))
                .isEqualByComparingTo("1");
    }

    @Test
    void annulationEntre72hEt24hRetientLaMoitie() {
        assertThat(ReservationServiceImpl.tauxRemboursement(LocalDateTime.now().plusHours(48)))
                .isEqualByComparingTo("0.50");
        assertThat(ReservationServiceImpl.tauxRemboursement(LocalDateTime.now().plusHours(30)))
                .isEqualByComparingTo("0.50");
    }

    @Test
    void annulationMoinsDe24hOuApresLeDebutNeRembourseRien() {
        assertThat(ReservationServiceImpl.tauxRemboursement(LocalDateTime.now().plusHours(10)))
                .isEqualByComparingTo("0");
        assertThat(ReservationServiceImpl.tauxRemboursement(LocalDateTime.now().minusHours(2)))
                .isEqualByComparingTo("0");
    }

    // ---------------------------------------------------------------- R7

    @Test
    void pasDePenaliteSiRetourALHeure() {
        LocalDateTime fin = LocalDateTime.of(2030, 1, 10, 10, 0);
        assertThat(contratService.calculerPenaliteRetard(fin, fin.minusHours(1), new BigDecimal("100")))
                .isEqualByComparingTo("0");
        assertThat(contratService.calculerPenaliteRetard(fin, fin, new BigDecimal("100")))
                .isEqualByComparingTo("0");
    }

    @Test
    void penaliteParJourDeRetardEntame() {
        LocalDateTime fin = LocalDateTime.of(2030, 1, 10, 10, 0);
        BigDecimal prix = new BigDecimal("100");
        // 1 heure de retard = 1 jour entamé : 1,5 x 100
        assertThat(contratService.calculerPenaliteRetard(fin, fin.plusHours(1), prix)).isEqualByComparingTo("150.00");
        // exactement 24 h = 1 jour
        assertThat(contratService.calculerPenaliteRetard(fin, fin.plusHours(24), prix)).isEqualByComparingTo("150.00");
        // 25 h = 2 jours entamés
        assertThat(contratService.calculerPenaliteRetard(fin, fin.plusHours(25), prix)).isEqualByComparingTo("300.00");
    }

    @Test
    void kilometrageSupplementaireAuDelaDe200KmParJour() {
        Reservation r = Reservation.builder()
                .dateDebut(LocalDateTime.of(2030, 1, 7, 10, 0))
                .dateFin(LocalDateTime.of(2030, 1, 10, 10, 0)).build();
        when(tarification.nbJours(any(), any())).thenReturn(3); // 3 x 200 = 600 km inclus

        assertThat(contratService.calculerKmSupplementaire(r, 500)).isEqualByComparingTo("0.00");
        assertThat(contratService.calculerKmSupplementaire(r, 600)).isEqualByComparingTo("0.00");
        assertThat(contratService.calculerKmSupplementaire(r, 700)).isEqualByComparingTo("20.00");
    }

    // ---------------------------------------------------------------- R8

    @Test
    void revisionDeclencheeQuandUnNouveauSeuilDe15000KmEstFranchi() {
        assertThat(contratService.revisionRequise(vehicule(15000, 14000))).isTrue();
        assertThat(contratService.revisionRequise(vehicule(30500, 29000))).isTrue();
        assertThat(contratService.revisionRequise(vehicule(31000, 30000))).isFalse();
        assertThat(contratService.revisionRequise(vehicule(14999, 0))).isFalse();
        assertThat(contratService.revisionRequise(vehicule(16000, 15000))).isFalse();
    }

    private Vehicule vehicule(int km, int kmDerniereRevision) {
        return Vehicule.builder().kilometrage(km).kmDerniereRevision(kmDerniereRevision).build();
    }
}
