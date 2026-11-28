package com.agence.location.mapper;

import com.agence.location.dto.response.ContratResponse;
import com.agence.location.entities.Contrat;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface ContratMapper {

    @Mapping(source = "reservation.id", target = "reservationId")
    ContratResponse toResponse(Contrat contrat);
}
