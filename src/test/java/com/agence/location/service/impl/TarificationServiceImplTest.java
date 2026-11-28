package com.agence.location.service.impl;

import com.agence.location.dao.TarifSaisonnierRepository;
import com.agence.location.dto.response.SimulationResponse;
import com.agence.location.entities.Categorie;
import com.agence.location.entities.Option;
import com.agence.location.entities.TarifSaisonnier;
import com.agence.location.entities.enums.CategorieType;
import com.agence.location.exception.BusinessException;
import com.agence.location.service.interfaces.TarificationService.OptionChoisie;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TarificationServiceImplTest {

    @Mock
    private TarifSaisonnierRepository tarifRepository;

    private TarificationServiceImpl service;
    private Categorie categorie;
    private LocalDateTime debut;

    @BeforeEach
    void setUp() {
        service = new TarificationServiceImpl(tarifRepository);
        categorie = Categorie.builder().id(1L).libelle(CategorieType.BERLINE)
                .prixJournalier(new BigDecimal("100.00")).caution(new BigDecimal("500.00")).build();
        debut = LocalDateTime.now().plusDays(10).withHour(10).withMinute(0).withSecond(0).withNano(0);
    }

    // ---------------------------------------------------------------- R3

    @Test
    void periodeDansLePasseEstRefusee() {
        LocalDateTime passe = LocalDateTime.now().minusDays(1);
        assertThatThrownBy(() -> service.validerPeriode(passe, passe.plusDays(3)))
                .isInstanceOf(BusinessException.class)
                .extracting(e -> ((BusinessException) e).getCode()).isEqualTo("RESERVATION_PASSEE");
    }

    @Test
    void dureeInferieureAUnJourEstRefusee() {
        assertThatThrownBy(() -> service.validerPeriode(debut, debut.plusHours(12)))
                .isInstanceOf(BusinessException.class)
                .extracting(e -> ((BusinessException) e).getCode()).isEqualTo("DUREE_MINIMALE");
    }

    @Test
    void dureeSuperieureATrenteJoursEstRefusee() {
        assertThatThrownBy(() -> service.validerPeriode(debut, debut.plusDays(31)))
                .isInstanceOf(BusinessException.class)
                .extracting(e -> ((BusinessException) e).getCode()).isEqualTo("DUREE_MAXIMALE");
    }

    @Test
    void dureesLimitesUnEtTrenteJoursSontAcceptees() {
        service.validerPeriode(debut, debut.plusDays(1));
        service.validerPeriode(debut, debut.plusDays(30));
    }

    @Test
    void toutePeriodeDe24hEntameeEstFacturee() {
        assertThat(service.nbJours(debut, debut.plusHours(24))).isEqualTo(1);
        assertThat(service.nbJours(debut, debut.plusHours(25))).isEqualTo(2);
        assertThat(service.nbJours(debut, debut.plusDays(7))).isEqualTo(7);
    }

    // ---------------------------------------------------------------- R4

    @Test
    void prixSansTarifSaisonnierNiRemise() {
        when(tarifRepository.findApplicables(any(), any(), eq(1L))).thenReturn(List.of());

        SimulationResponse r = service.calculer(categorie, debut, debut.plusDays(3), List.of());

        assertThat(r.nbJours()).isEqualTo(3);
        assertThat(r.prixBase()).isEqualByComparingTo("300.00");
        assertThat(r.tauxRemise()).isEqualByComparingTo("0");
        assertThat(r.total()).isEqualByComparingTo("300.00");
        assertThat(r.acompte()).isEqualByComparingTo("90.00");
        assertThat(r.caution()).isEqualByComparingTo("500.00");
    }

    @Test
    void coefficientSaisonnierAppliqueJourParJour() {
        // Seul le premier jour est en haute saison (x1,5) : 150 + 100 + 100
        TarifSaisonnier hauteSaison = TarifSaisonnier.builder()
                .dateDebut(debut.toLocalDate()).dateFin(debut.toLocalDate())
                .coefficient(new BigDecimal("1.50")).build();
        when(tarifRepository.findApplicables(any(), any(), eq(1L))).thenReturn(List.of(hauteSaison));

        SimulationResponse r = service.calculer(categorie, debut, debut.plusDays(3), List.of());

        assertThat(r.prixBase()).isEqualByComparingTo("350.00");
        assertThat(r.detailJours()).hasSize(3);
        assertThat(r.detailJours().get(0).prix()).isEqualByComparingTo("150.00");
        assertThat(r.detailJours().get(1).prix()).isEqualByComparingTo("100.00");
    }

    @Test
    void tarifDeLaCategorieL_emporteSurTarifGeneral() {
        LocalDate jour = debut.toLocalDate();
        TarifSaisonnier general = TarifSaisonnier.builder().dateDebut(jour).dateFin(jour)
                .coefficient(new BigDecimal("2.00")).build();
        TarifSaisonnier specifique = TarifSaisonnier.builder().dateDebut(jour).dateFin(jour)
                .coefficient(new BigDecimal("1.20")).categorie(categorie).build();
        when(tarifRepository.findApplicables(any(), any(), eq(1L))).thenReturn(List.of(general, specifique));

        SimulationResponse r = service.calculer(categorie, debut, debut.plusDays(1), List.of());

        assertThat(r.prixBase()).isEqualByComparingTo("120.00");
    }

    @Test
    void remiseDeDixPourCentDesSeptJours() {
        when(tarifRepository.findApplicables(any(), any(), eq(1L))).thenReturn(List.of());

        SimulationResponse r = service.calculer(categorie, debut, debut.plusDays(7), List.of());

        assertThat(r.prixBase()).isEqualByComparingTo("700.00");
        assertThat(r.tauxRemise()).isEqualByComparingTo("0.10");
        assertThat(r.montantRemise()).isEqualByComparingTo("70.00");
        assertThat(r.total()).isEqualByComparingTo("630.00");
        assertThat(r.acompte()).isEqualByComparingTo("189.00");
    }

    @Test
    void remiseDeQuinzePourCentDesQuinzeJours() {
        when(tarifRepository.findApplicables(any(), any(), eq(1L))).thenReturn(List.of());

        SimulationResponse r = service.calculer(categorie, debut, debut.plusDays(15), List.of());

        assertThat(r.total()).isEqualByComparingTo("1275.00");
    }

    @Test
    void pasDeRemiseA6Jours() {
        assertThat(TarificationServiceImpl.tauxRemise(6)).isEqualByComparingTo("0");
        assertThat(TarificationServiceImpl.tauxRemise(7)).isEqualByComparingTo("0.10");
        assertThat(TarificationServiceImpl.tauxRemise(14)).isEqualByComparingTo("0.10");
        assertThat(TarificationServiceImpl.tauxRemise(15)).isEqualByComparingTo("0.15");
    }

    @Test
    void coutDesOptionsEstAjouteAuPrixDeBase() {
        when(tarifRepository.findApplicables(any(), any(), eq(1L))).thenReturn(List.of());
        Option gps = Option.builder().id(1L).libelle("GPS").prixParJour(new BigDecimal("5.00")).build();

        // 2 jours : 200 de base + 5 x 2 (quantité) x 2 jours = 20
        SimulationResponse r = service.calculer(categorie, debut, debut.plusDays(2),
                List.of(new OptionChoisie(gps, 2)));

        assertThat(r.montantOptions()).isEqualByComparingTo("20.00");
        assertThat(r.total()).isEqualByComparingTo("220.00");
    }
}
