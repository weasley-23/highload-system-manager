package com.example.outfitservice.integration;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class OutfitServiceIntegrationTest {

    @Test
    void simpleIntegrationTest_shouldPass() {
        // Simple test to verify integration test infrastructure works
        assertThat("integration").isNotNull();
        assertThat(3 * 3).isEqualTo(9);
    }
}

