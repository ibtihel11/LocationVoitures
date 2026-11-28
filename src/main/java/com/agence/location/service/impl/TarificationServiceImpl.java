package com.agence.location.service.impl;

import com.agence.location.dao.TarifSaisonnierRepository;
import com.agence.location.dto.response.SimulationResponse;
import com.agence.location.dto.response.SimulationResponse.JourTarifaire;
import com.agence.location.entities.Categorie;
import com.agence.location.entities.TarifSaisonnier;
import com.agence.location.exception.BusinessException;
import com.agence.location.service.interfaces.TarificationService;
import com.agence.location.util.Montants;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class TarificationServiceImpl implements TarificationService {

    static final int DUREE_MIN_JOURS = 1;
    static final int DUREE_MAX_JOURS = 30;
    private static final long SECONDES_PAR_JOUR = 86_400L;

    private final TarifSaisonnierRepository tarifRepository;

    @Override
    public void validerPeriode(LocalDateTime debut, LocalDateTime fin) {
        if (debut == null || fin == null) {
            throw new BusinessException("PERIODE_INVALIDE", "Les dates de début et de fin sont obligatoires.");
        }
        if (debut.isBefore(LocalDateTime.now())) {
            throw new BusinessException("RESERVATION_PASSEE", "Aucune réservation n'est possible dans le passé.");
        }
        if (!fin.isAfter(debut)) {
            throw new BusinessException("PERIODE_INVALIDE", "La date de fin doit être postérieure à la date de début.");
        }
        long secondes = Duration.between(debut, fin).getSeconds();
        if (secondes < DUREE_MIN_JOURS * SECONDES_PAR_JOUR) {
            throw new BusinessException("DUREE_MINIMALE",
                    "La durée minimale de location est de " + DUREE_MIN_JOURS + " jour.");
        }
        if (nbJours(debut, fin) > DUREE_MAX_JOURS) {
            throw new BusinessException("DUREE_MAXIMALE",
                    "La durée maximale de location est de " + DUREE_MAX_JOURS + " jours.");
        }
    }

    /** Toute journée de 24 h entamée est facturée. */
    @Override
    public int nbJours(LocalDateTime debut, LocalDateTime fin) {
        long secondes = Duration.between(debut, fin).getSeconds();
        return (int) Math.max(1, (secondes + SECONDES_PAR_JOUR - 1) / SECONDES_PAR_JOUR);
    }

    @Override
    public SimulationResponse calculer(Categorie categorie, LocalDateTime debut, LocalDateTime fin,
                                       List<OptionChoisie> options) {
        int nbJours = nbJours(debut, fin);
        LocalDate premierJour = debut.toLocalDate();
        LocalDate dernierJour = premierJour.plusDays(nbJours - 1L);

        List<TarifSaisonnier> tarifs = tarifRepository.findApplicables(premierJour, dernierJour, categorie.getId());

        // R4 : prix de base calculé jour par jour avec le coefficient saisonnier applicable
        List<JourTarifaire> detail = new ArrayList<>();
        BigDecimal prixBase = BigDecimal.ZERO;
        for (int i = 0; i < nbJours; i++) {
            LocalDate jour = premierJour.plusDays(i);
            BigDecimal coefficient = coefficientDuJour(tarifs, jour);
            BigDecimal prixJour = Montants.arrondir(categorie.getPrixJournalier().multiply(coefficient));
            detail.add(new JourTarifaire(jour, coefficient, prixJour));
            prixBase = prixBase.add(prixJour);
        }

        BigDecimal montantOptions = BigDecimal.ZERO;
        if (options != null) {
            for (OptionChoisie choix : options) {
                montantOptions = montantOptions.add(choix.option().getPrixParJour()
                        .multiply(BigDecimal.valueOf(choix.quantite()))
                        .multiply(BigDecimal.valueOf(nbJours)));
            }
        }
        montantOptions = Montants.arrondir(montantOptions);

        // Remise de durée appliquée sur le sous-total (base + options)
        BigDecimal sousTotal = prixBase.add(montantOptions);
        BigDecimal tauxRemise = tauxRemise(nbJours);
        BigDecimal remise = Montants.arrondir(sousTotal.multiply(tauxRemise));
        BigDecimal total = Montants.arrondir(sousTotal.subtract(remise));

        return new SimulationResponse(nbJours, Montants.arrondir(prixBase), montantOptions, tauxRemise,
                remise, total, Montants.acompte(total), categorie.getCaution(), detail);
    }

    /** 10 % à partir de 7 jours, 15 % à partir de 15 jours. */
    static BigDecimal tauxRemise(int nbJours) {
        if (nbJours >= 15) {
            return new BigDecimal("0.15");
        }
        if (nbJours >= 7) {
            return new BigDecimal("0.10");
        }
        return BigDecimal.ZERO;
    }

    /**
     * Un tarif propre à la catégorie l'emporte sur un tarif général ; à spécificité égale,
     * le tarif commençant le plus tard est retenu. Sans tarif applicable : coefficient 1.
     */
    private BigDecimal coefficientDuJour(List<TarifSaisonnier> tarifs, LocalDate jour) {
        return tarifs.stream()
                .filter(t -> !jour.isBefore(t.getDateDebut()) && !jour.isAfter(t.getDateFin()))
                .max(Comparator.<TarifSaisonnier, Boolean>comparing(t -> t.getCategorie() != null)
                        .thenComparing(TarifSaisonnier::getDateDebut))
                .map(TarifSaisonnier::getCoefficient)
                .orElse(BigDecimal.ONE);
    }
}
