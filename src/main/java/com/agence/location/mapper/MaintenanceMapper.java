package com.agence.location.mapper;

import com.agence.location.dto.request.MaintenanceRequest;
import com.agence.location.dto.response.MaintenanceResponse;
import com.agence.location.entities.Maintenance;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface MaintenanceMapper {

    @Mapping(source = "vehicule.id", target = "vehiculeId")
    MaintenanceResponse toResponse(Maintenance maintenance);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "vehicule", ignore = true)
    Maintenance toEntity(MaintenanceRequest request);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "vehicule", ignore = true)
    void update(MaintenanceRequest request, @MappingTarget Maintenance maintenance);
}
