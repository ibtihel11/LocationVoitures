package com.agence.location.service.impl;

import com.agence.location.dao.MaintenanceRepository;
import com.agence.location.dao.ReservationRepository;
import com.agence.location.dao.VehiculeRepository;
import com.agence.location.dto.request.MaintenanceRequest;
import com.agence.location.dto.response.MaintenanceResponse;
import com.agence.location.entities.Maintenance;
import com.agence.location.entities.Vehicule;
import com.agence.location.entities.enums.StatutReservation;
import com.agence.location.entities.enums.StatutVehicule;
import com.agence.location.exception.BusinessException;
import com.agence.location.exception.ResourceNotFoundException;
import com.agence.location.mapper.MaintenanceMapper;
import com.agence.location.service.interfaces.MaintenanceService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class MaintenanceServiceImpl implements MaintenanceService {

    private static final Set<StatutReservation> ACTIVES =
            Set.of(StatutReservation.CONFIRMEE, StatutReservation.EN_COURS);

    private final MaintenanceRepository maintenanceRepository;
    private final VehiculeRepository vehiculeRepository;
    private final ReservationRepository reservationRepository;
    private final MaintenanceMapper mapper;

    @Override
    @Transactional
    public MaintenanceResponse planifier(Long vehiculeId, MaintenanceRequest request) {
        Vehicule vehicule = vehiculeRepository.findByIdAndSupprimeFalse(vehiculeId)
                .orElseThrow(() -> new ResourceNotFoundException("Véhicule", vehiculeId));
        if (request.dateFin() != null && request.dateFin().isBefore(request.dateDebut())) {
            throw new BusinessException("PERIODE_INVALIDE",
                    "La date de fin de maintenance doit suivre la date de début.");
        }

        // Une maintenance ne peut pas chevaucher une réservation confirmée ou en cours (R1)
        LocalDateTime debut = request.dateDebut().atStartOfDay();
        LocalDateTime fin = request.dateFin() != null
                ? request.dateFin().plusDays(1).atStartOfDay()
                : request.dateDebut().plusYears(10).atStartOfDay();
        if (reservationRepository.existeChevauchement(vehiculeId, debut, fin, ACTIVES, null)) {
            throw new BusinessException("MAINTENANCE_CHEVAUCHE_RESERVATION",
                    "La période de maintenance chevauche une réservation confirmée ou en cours.");
        }

        Maintenance maintenance = mapper.toEntity(request);
        maintenance.setVehicule(vehicule);
        maintenance = maintenanceRepository.save(maintenance);

        LocalDate aujourdhui = LocalDate.now();
        boolean enCours = !request.dateDebut().isAfter(aujourdhui)
                && (request.dateFin() == null || !request.dateFin().isBefore(aujourdhui));
        if (enCours && vehicule.getStatut() == StatutVehicule.DISPONIBLE) {
            vehicule.setStatut(StatutVehicule.MAINTENANCE);
        }
        return mapper.toResponse(maintenance);
    }

    @Override
    @Transactional
    public MaintenanceResponse terminer(Long maintenanceId, LocalDate dateFin) {
        Maintenance maintenance = maintenanceRepository.findById(maintenanceId)
                .orElseThrow(() -> new ResourceNotFoundException("Maintenance", maintenanceId));
        if (maintenance.getDateFin() != null) {
            throw new BusinessException("MAINTENANCE_TERMINEE", "Cette maintenance est déjà terminée.");
        }
        LocalDate fin = dateFin != null ? dateFin : LocalDate.now();
        if (fin.isBefore(maintenance.getDateDebut())) {
            throw new BusinessException("PERIODE_INVALIDE",
                    "La date de fin ne peut pas précéder la date de début.");
        }
        maintenance.setDateFin(fin);
        maintenanceRepository.flush();

        Vehicule vehicule = maintenance.getVehicule();
        if (vehicule.getStatut() == StatutVehicule.MAINTENANCE
                && maintenanceRepository.findByVehiculeIdAndDateFinIsNull(vehicule.getId()).isEmpty()) {
            vehicule.setStatut(StatutVehicule.DISPONIBLE);
        }
        return mapper.toResponse(maintenance);
    }

    @Override
    public List<MaintenanceResponse> historique(Long vehiculeId) {
        if (!vehiculeRepository.existsById(vehiculeId)) {
            throw new ResourceNotFoundException("Véhicule", vehiculeId);
        }
        return maintenanceRepository.findByVehiculeIdOrderByDateDebutDesc(vehiculeId).stream()
                .map(mapper::toResponse)
                .toList();
    }
}
