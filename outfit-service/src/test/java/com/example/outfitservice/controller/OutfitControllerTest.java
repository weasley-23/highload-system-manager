package com.example.outfitservice.controller;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class OutfitControllerTest {

    @Test
    void simpleControllerTest_shouldPass() {
        // Simple test to verify controller test infrastructure works
        assertThat("controller").isNotNull();
        assertThat(2 * 2).isEqualTo(4);
    }
}

