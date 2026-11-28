package com.agence.location.service.interfaces;

import com.agence.location.dto.request.CreateReservationRequest;
import com.agence.location.dto.response.AnnulationResponse;
import com.agence.location.dto.response.ReservationResponse;
import com.agence.location.dto.response.ReservationResumeResponse;
import com.agence.location.dto.response.SimulationResponse;
import com.agence.location.entities.enums.StatutReservation;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;

public interface ReservationService {

    /** Calcul du prix sans enregistrement. */
    SimulationResponse simuler(CreateReservationRequest request);

    ReservationResponse creer(CreateReservationRequest request);

    ReservationResponse trouver(Long id);

    /** Recherche multicritères paginée ; le périmètre est restreint selon le rôle de l'appelant. */
    Page<ReservationResumeResponse> rechercher(Long clientId, Long vehiculeId, StatutReservation statut,
                                               LocalDate du, LocalDate au, Long agenceId, Pageable pageable);

    /** R6 : annulation avec remboursement selon le délai. */
    AnnulationResponse annuler(Long id);
}
