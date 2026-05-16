package com.example.outfitservice.mapper;

import com.example.outfitservice.dto.OutfitDto;
import com.example.outfitservice.dto.OutfitItemLinkDto;
import com.example.outfitservice.entity.Outfit;
import com.example.outfitservice.entity.OutfitRole;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class OutfitMapperTest {

    private final OutfitMapper mapper = new OutfitMapperImpl();

    @Test
    void toDto_shouldMapScalarFields() {
        Outfit outfit = new Outfit();
        outfit.setId(1L);
        outfit.setTitle("Office outfit");
        outfit.setUserId(7L);

        OutfitDto dto = mapper.toDto(outfit);

        assertThat(dto.id()).isEqualTo(1L);
        assertThat(dto.title()).isEqualTo("Office outfit");
        assertThat(dto.userId()).isEqualTo(7L);
        assertThat(dto.items()).isNull();
    }

    @Test
    void toDto_shouldReturnNull_whenEntityIsNull() {
        assertThat(mapper.toDto(null)).isNull();
    }

    @Test
    void toEntity_shouldMapScalarFields() {
        OutfitDto dto = new OutfitDto(
                1L,
                "Office outfit",
                7L,
                List.of(new OutfitItemLinkDto(10L, OutfitRole.TOP))
        );

        Outfit outfit = mapper.toEntity(dto);

        assertThat(outfit.getId()).isEqualTo(1L);
        assertThat(outfit.getTitle()).isEqualTo("Office outfit");
        assertThat(outfit.getUserId()).isEqualTo(7L);
    }

    @Test
    void toEntity_shouldReturnNull_whenDtoIsNull() {
        assertThat(mapper.toEntity(null)).isNull();
    }

    @Test
    void updateEntityFromDto_shouldCopyFields() {
        Outfit outfit = new Outfit();
        outfit.setId(1L);
        outfit.setTitle("Old title");
        outfit.setUserId(1L);
        OutfitDto dto = new OutfitDto(2L, "New title", 9L, null);

        mapper.updateEntityFromDto(dto, outfit);

        assertThat(outfit.getId()).isEqualTo(2L);
        assertThat(outfit.getTitle()).isEqualTo("New title");
        assertThat(outfit.getUserId()).isEqualTo(9L);
    }

    @Test
    void updateEntityFromDto_shouldKeepEntity_whenDtoIsNull() {
        Outfit outfit = new Outfit();
        outfit.setTitle("Old title");

        mapper.updateEntityFromDto(null, outfit);

        assertThat(outfit.getTitle()).isEqualTo("Old title");
    }
}
