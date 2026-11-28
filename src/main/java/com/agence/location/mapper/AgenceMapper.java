package com.agence.location.mapper;

import com.agence.location.dto.request.AgenceRequest;
import com.agence.location.dto.response.AgenceResponse;
import com.agence.location.entities.Agence;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface AgenceMapper {

    AgenceResponse toResponse(Agence agence);

    @Mapping(target = "id", ignore = true)
    Agence toEntity(AgenceRequest request);

    @Mapping(target = "id", ignore = true)
    void update(AgenceRequest request, @MappingTarget Agence agence);
}
