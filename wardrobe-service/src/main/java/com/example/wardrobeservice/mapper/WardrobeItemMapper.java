package com.example.wardrobeservice.mapper;

import com.example.wardrobeservice.dto.WardrobeItemDto;
import com.example.wardrobeservice.entity.WardrobeItem;
import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface WardrobeItemMapper {

    WardrobeItemDto toDto(WardrobeItem item);

    WardrobeItem toEntity(WardrobeItemDto dto);

    void updateEntityFromDto(WardrobeItemDto dto, @MappingTarget WardrobeItem item);
}
