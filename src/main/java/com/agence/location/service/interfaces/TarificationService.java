package com.agence.location.service.interfaces;

import com.agence.location.dto.response.SimulationResponse;
import com.agence.location.entities.Categorie;
import com.agence.location.entities.Option;

import java.time.LocalDateTime;
import java.util.List;

/** Règles R3 (durée) et R4 (tarification). */
public interface TarificationService {

    /** Option retenue avec sa quantité. */
    record OptionChoisie(Option option, int quantite) {
    }

    /** R3 : pas de réservation dans le passé, durée entre 1 et 30 jours. */
    void validerPeriode(LocalDateTime debut, LocalDateTime fin);

    /** Nombre de jours facturés : toute journée entamée compte. */
    int nbJours(LocalDateTime debut, LocalDateTime fin);

    /** R4 : prix de base saisonnier + options, remises de durée, acompte et caution. */
    SimulationResponse calculer(Categorie categorie, LocalDateTime debut, LocalDateTime fin,
                                List<OptionChoisie> options);
}
