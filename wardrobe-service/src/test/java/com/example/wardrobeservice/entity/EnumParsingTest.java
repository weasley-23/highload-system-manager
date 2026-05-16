package com.example.wardrobeservice.entity;

import com.example.wardrobeservice.entity.enums.ItemType;
import com.example.wardrobeservice.entity.enums.Season;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class EnumParsingTest {

    @Test
    void itemTypeFromString_shouldNormalizeKnownAliases() {
        assertThat(ItemType.fromString("t-shirt")).isEqualTo(ItemType.T_SHIRT);
        assertThat(ItemType.fromString("pants")).isEqualTo(ItemType.PANTS);
        assertThat(ItemType.fromString("shirt")).isEqualTo(ItemType.SHIRT);
        assertThat(ItemType.fromString("jacket")).isEqualTo(ItemType.JACKET);
    }

    @Test
    void itemTypeFromString_shouldRejectUnknownValue() {
        assertThatThrownBy(() -> ItemType.fromString("unknown"))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void seasonFromString_shouldNormalizeKnownAliases() {
        assertThat(Season.fromString("allseason")).isEqualTo(Season.ALL_SEASONS);
        assertThat(Season.fromString("all-season")).isEqualTo(Season.ALL_SEASONS);
        assertThat(Season.fromString("allseasons")).isEqualTo(Season.ALL_SEASONS);
        assertThat(Season.fromString("summer")).isEqualTo(Season.SUMMER);
    }

    @Test
    void seasonFromString_shouldRejectUnknownValue() {
        assertThatThrownBy(() -> Season.fromString("monsoon"))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
