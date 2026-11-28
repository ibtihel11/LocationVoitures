package com.agence.location.mapper;

import com.agence.location.dto.request.TarifSaisonnierRequest;
import com.agence.location.dto.response.TarifSaisonnierResponse;
import com.agence.location.entities.TarifSaisonnier;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface TarifSaisonnierMapper {

    @Mapping(source = "categorie.id", target = "categorieId")
    TarifSaisonnierResponse toResponse(TarifSaisonnier tarif);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "categorie", ignore = true)
    TarifSaisonnier toEntity(TarifSaisonnierRequest request);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "categorie", ignore = true)
    void update(TarifSaisonnierRequest request, @MappingTarget TarifSaisonnier tarif);
}
