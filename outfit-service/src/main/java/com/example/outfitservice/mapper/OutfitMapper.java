package com.example.outfitservice.mapper;

import com.example.outfitservice.dto.OutfitDto;
import com.example.outfitservice.entity.Outfit;
import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface OutfitMapper {

    OutfitDto toDto(Outfit outfit);

    Outfit toEntity(OutfitDto outfitDto);

    void updateEntityFromDto(OutfitDto outfitDto, @MappingTarget Outfit outfit);
}
