package com.example.wardrobeservice.mapper;

import com.example.wardrobeservice.dto.WardrobeItemDto;
import com.example.wardrobeservice.entity.WardrobeItem;
import com.example.wardrobeservice.entity.enums.ItemType;
import com.example.wardrobeservice.entity.enums.Season;
import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;

class WardrobeItemMapperTest {

    private final WardrobeItemMapper mapper = new WardrobeItemMapperImpl();

    @Test
    void toDto_shouldMapFields() {
        WardrobeItem item = WardrobeItem.builder()
                .id(1L)
                .ownerId(7L)
                .type(ItemType.SHIRT)
                .brand("Nike")
                .color("Blue")
                .season(Season.SUMMER)
                .imageUrl("image.jpg")
                .createdAt(Instant.now())
                .build();

        WardrobeItemDto dto = mapper.toDto(item);

        assertThat(dto.id()).isEqualTo(1L);
        assertThat(dto.ownerId()).isEqualTo(7L);
        assertThat(dto.type()).isEqualTo(ItemType.SHIRT);
        assertThat(dto.brand()).isEqualTo("Nike");
        assertThat(dto.color()).isEqualTo("Blue");
        assertThat(dto.season()).isEqualTo(Season.SUMMER);
        assertThat(dto.imageUrl()).isEqualTo("image.jpg");
    }

    @Test
    void toDto_shouldReturnNull_whenItemIsNull() {
        assertThat(mapper.toDto(null)).isNull();
    }

    @Test
    void toEntity_shouldMapFields() {
        WardrobeItemDto dto = new WardrobeItemDto(
                1L, ItemType.SHIRT, "Nike", "Blue", Season.SUMMER, "image.jpg", 7L
        );

        WardrobeItem item = mapper.toEntity(dto);

        assertThat(item.getId()).isEqualTo(1L);
        assertThat(item.getOwnerId()).isEqualTo(7L);
        assertThat(item.getType()).isEqualTo(ItemType.SHIRT);
        assertThat(item.getBrand()).isEqualTo("Nike");
        assertThat(item.getColor()).isEqualTo("Blue");
        assertThat(item.getSeason()).isEqualTo(Season.SUMMER);
        assertThat(item.getImageUrl()).isEqualTo("image.jpg");
    }

    @Test
    void toEntity_shouldReturnNull_whenDtoIsNull() {
        assertThat(mapper.toEntity(null)).isNull();
    }

    @Test
    void updateEntityFromDto_shouldCopyFields() {
        WardrobeItem item = WardrobeItem.builder()
                .id(1L)
                .ownerId(1L)
                .type(ItemType.SHIRT)
                .brand("Old")
                .color("Black")
                .season(Season.WINTER)
                .imageUrl("old.jpg")
                .build();
        WardrobeItemDto dto = new WardrobeItemDto(
                2L, ItemType.JACKET, "New", "Red", Season.AUTUMN, "new.jpg", 9L
        );

        mapper.updateEntityFromDto(dto, item);

        assertThat(item.getId()).isEqualTo(2L);
        assertThat(item.getOwnerId()).isEqualTo(9L);
        assertThat(item.getType()).isEqualTo(ItemType.JACKET);
        assertThat(item.getBrand()).isEqualTo("New");
        assertThat(item.getColor()).isEqualTo("Red");
        assertThat(item.getSeason()).isEqualTo(Season.AUTUMN);
        assertThat(item.getImageUrl()).isEqualTo("new.jpg");
    }

    @Test
    void updateEntityFromDto_shouldKeepEntity_whenDtoIsNull() {
        WardrobeItem item = WardrobeItem.builder()
                .brand("Old")
                .build();

        mapper.updateEntityFromDto(null, item);

        assertThat(item.getBrand()).isEqualTo("Old");
    }
}
