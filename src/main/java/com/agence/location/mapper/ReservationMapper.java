package com.agence.location.mapper;

import com.agence.location.dto.response.LigneOptionResponse;
import com.agence.location.dto.response.ReservationResponse;
import com.agence.location.dto.response.ReservationResumeResponse;
import com.agence.location.entities.LigneOption;
import com.agence.location.entities.Reservation;
import com.agence.location.util.Montants;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring",
        uses = {ClientMapper.class, VehiculeMapper.class, AgenceMapper.class},
        imports = Montants.class)
public interface ReservationMapper {

    @Mapping(target = "acompte", expression = "java(Montants.acompte(reservation.getMontantEstime()))")
    @Mapping(source = "lignesOptions", target = "options")
    ReservationResponse toResponse(Reservation reservation);

    ReservationResumeResponse toResume(Reservation reservation);

    @Mapping(source = "option.id", target = "optionId")
    @Mapping(source = "option.libelle", target = "libelle")
    LigneOptionResponse toLigne(LigneOption ligne);
}
