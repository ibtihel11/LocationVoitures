package com.agence.location.mapper;

import com.agence.location.dto.response.PaiementResponse;
import com.agence.location.entities.Paiement;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface PaiementMapper {

    @Mapping(source = "reservation.id", target = "reservationId")
    PaiementResponse toResponse(Paiement paiement);
}
