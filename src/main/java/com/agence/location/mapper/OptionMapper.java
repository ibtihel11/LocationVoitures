package com.agence.location.mapper;

import com.agence.location.dto.request.OptionRequest;
import com.agence.location.dto.response.OptionResponse;
import com.agence.location.entities.Option;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface OptionMapper {

    OptionResponse toResponse(Option option);

    @Mapping(target = "id", ignore = true)
    Option toEntity(OptionRequest request);

    @Mapping(target = "id", ignore = true)
    void update(OptionRequest request, @MappingTarget Option option);
}
