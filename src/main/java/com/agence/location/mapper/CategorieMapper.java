package com.agence.location.mapper;

import com.agence.location.dto.request.CategorieRequest;
import com.agence.location.dto.response.CategorieResponse;
import com.agence.location.entities.Categorie;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface CategorieMapper {

    CategorieResponse toResponse(Categorie categorie);

    @Mapping(target = "id", ignore = true)
    Categorie toEntity(CategorieRequest request);

    @Mapping(target = "id", ignore = true)
    void update(CategorieRequest request, @MappingTarget Categorie categorie);
}
