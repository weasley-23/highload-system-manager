package com.example.wardrobeservice.config;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class WardrobeConfigTest {

    @Test
    void wardrobeServiceOpenAPI_shouldExposeInfoAndRootServer() {
        var openApi = new OpenApiConfig().wardrobeServiceOpenAPI();

        assertThat(openApi.getInfo().getTitle()).isEqualTo("Wardrobe Service API");
        assertThat(openApi.getInfo().getVersion()).isEqualTo("v0");
        assertThat(openApi.getServers()).hasSize(1);
        assertThat(openApi.getServers().get(0).getUrl()).isEqualTo("/");
    }

    @Test
    void webClientBuilder_shouldCreateBuilder() {
        assertThat(new WebClientConfig().webClientBuilder()).isNotNull();
    }
}
