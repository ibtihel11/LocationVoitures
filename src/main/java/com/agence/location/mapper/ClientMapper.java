package com.agence.location.mapper;

import com.agence.location.dto.request.ClientRequest;
import com.agence.location.dto.response.ClientResponse;
import com.agence.location.dto.response.ClientResume;
import com.agence.location.entities.Client;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface ClientMapper {

    ClientResponse toResponse(Client client);

    ClientResume toResume(Client client);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "supprime", ignore = true)
    @Mapping(target = "utilisateur", ignore = true)
    Client toEntity(ClientRequest request);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "supprime", ignore = true)
    @Mapping(target = "utilisateur", ignore = true)
    void update(ClientRequest request, @MappingTarget Client client);
}
