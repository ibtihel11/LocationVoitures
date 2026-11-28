package com.agence.location.service.interfaces;

import com.agence.location.dto.request.MaintenanceRequest;
import com.agence.location.dto.response.MaintenanceResponse;

import java.time.LocalDate;
import java.util.List;

public interface MaintenanceService {

    MaintenanceResponse planifier(Long vehiculeId, MaintenanceRequest request);

    /** Clôture une maintenance ; le véhicule redevient disponible s'il n'a plus de maintenance ouverte. */
    MaintenanceResponse terminer(Long maintenanceId, LocalDate dateFin);

    /** Historique de maintenance d'un véhicule. */
    List<MaintenanceResponse> historique(Long vehiculeId);
}
