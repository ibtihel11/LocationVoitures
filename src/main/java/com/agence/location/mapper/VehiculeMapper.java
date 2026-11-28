package com.agence.location.mapper;

import com.agence.location.dto.request.VehiculeRequest;
import com.agence.location.dto.response.VehiculeResponse;
import com.agence.location.dto.response.VehiculeResume;
import com.agence.location.entities.Vehicule;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface VehiculeMapper {

    @Mapping(source = "agence.id", target = "agenceId")
    @Mapping(source = "agence.nom", target = "agenceNom")
    @Mapping(source = "categorie.id", target = "categorieId")
    @Mapping(source = "categorie.libelle", target = "categorie")
    @Mapping(source = "categorie.prixJournalier", target = "prixJournalier")
    VehiculeResponse toResponse(Vehicule vehicule);

    @Mapping(source = "categorie.libelle", target = "categorie")
    VehiculeResume toResume(Vehicule vehicule);

    /** Les relations, le statut et le suivi de révision sont renseignés par le service. */
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "agence", ignore = true)
    @Mapping(target = "categorie", ignore = true)
    @Mapping(target = "statut", ignore = true)
    @Mapping(target = "kmDerniereRevision", ignore = true)
    @Mapping(target = "supprime", ignore = true)
    Vehicule toEntity(VehiculeRequest request);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "agence", ignore = true)
    @Mapping(target = "categorie", ignore = true)
    @Mapping(target = "statut", ignore = true)
    @Mapping(target = "kmDerniereRevision", ignore = true)
    @Mapping(target = "supprime", ignore = true)
    void update(VehiculeRequest request, @MappingTarget Vehicule vehicule);
}
