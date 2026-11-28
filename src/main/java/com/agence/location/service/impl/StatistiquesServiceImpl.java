package com.agence.location.service.impl;

import com.agence.location.dao.PaiementRepository;
import com.agence.location.dao.ReservationRepository;
import com.agence.location.dao.VehiculeRepository;
import com.agence.location.dto.response.StatistiquesResponse;
import com.agence.location.entities.enums.RoleNom;
import com.agence.location.entities.enums.StatutReservation;
import com.agence.location.entities.enums.StatutVehicule;
import com.agence.location.security.CurrentUser;
import com.agence.location.service.interfaces.StatistiquesService;
import com.agence.location.util.Montants;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.EnumMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class StatistiquesServiceImpl implements StatistiquesService {

    private final VehiculeRepository vehiculeRepository;
    private final ReservationRepository reservationRepository;
    private final PaiementRepository paiementRepository;
    private final CurrentUser currentUser;

    @Override
    public StatistiquesResponse calculer() {
        Map<StatutVehicule, Long> parStatut = new EnumMap<>(StatutVehicule.class);
        for (StatutVehicule s : StatutVehicule.values()) {
            parStatut.put(s, vehiculeRepository.countByStatutAndSupprimeFalse(s));
        }
        long nbVehicules = vehiculeRepository.countBySupprimeFalse();

        // Le GESTIONNAIRE_FLOTTE ne voit que la flotte
        if (!currentUser.hasRole(RoleNom.ADMIN)) {
            return new StatistiquesResponse(nbVehicules, parStatut, null, null, null);
        }

        Map<StatutReservation, Long> reservations = new EnumMap<>(StatutReservation.class);
        for (StatutReservation s : StatutReservation.values()) {
            reservations.put(s, reservationRepository.countByStatut(s));
        }
        BigDecimal rembourse = Montants.arrondir(paiementRepository.totalRembourse());
        BigDecimal ca = Montants.arrondir(paiementRepository.chiffreAffairesBrut()).subtract(rembourse);
        return new StatistiquesResponse(nbVehicules, parStatut, reservations, ca, rembourse);
    }
}
