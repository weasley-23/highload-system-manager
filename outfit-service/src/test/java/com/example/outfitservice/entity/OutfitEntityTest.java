package com.example.outfitservice.entity;

import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;

class OutfitEntityTest {

    @Test
    void onCreate_shouldSetCreatedAt_whenMissing() {
        Outfit outfit = new Outfit();

        outfit.onCreate();

        assertThat(outfit.getCreatedAt()).isNotNull();
    }

    @Test
    void onCreate_shouldKeepExistingCreatedAt() {
        Outfit outfit = new Outfit();
        Instant createdAt = Instant.parse("2026-01-01T00:00:00Z");
        outfit.setCreatedAt(createdAt);

        outfit.onCreate();

        assertThat(outfit.getCreatedAt()).isEqualTo(createdAt);
    }

    @Test
    void outfitItem_shouldReadAndWriteEmbeddedIdFields() {
        OutfitItem item = new OutfitItem();

        item.setOutfitId(1L);
        item.setItemId(10L);

        assertThat(item.getOutfitId()).isEqualTo(1L);
        assertThat(item.getItemId()).isEqualTo(10L);
    }

    @Test
    void outfitItem_shouldCreateId_whenSetterCalledAfterNullId() {
        OutfitItem item = new OutfitItem();
        item.setId(null);

        assertThat(item.getOutfitId()).isNull();
        assertThat(item.getItemId()).isNull();

        item.setOutfitId(1L);
        item.setItemId(10L);

        assertThat(item.getId()).isNotNull();
        assertThat(item.getOutfitId()).isEqualTo(1L);
        assertThat(item.getItemId()).isEqualTo(10L);
    }

    @Test
    void outfitItemId_shouldImplementEquality() {
        OutfitItemId id = new OutfitItemId(1L, 10L);
        OutfitItemId same = new OutfitItemId(1L, 10L);
        OutfitItemId different = new OutfitItemId(2L, 10L);

        assertThat(id).isEqualTo(id);
        assertThat(id).isEqualTo(same);
        assertThat(id).hasSameHashCodeAs(same);
        assertThat(id).isNotEqualTo(different);
        assertThat(id).isNotEqualTo("not an id");
    }
}
