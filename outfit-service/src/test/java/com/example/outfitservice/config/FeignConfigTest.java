package com.example.outfitservice.config;

import feign.Logger;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class FeignConfigTest {

    @Test
    void feignLoggerLevel_shouldBeBasic() {
        assertThat(new FeignConfig().feignLoggerLevel()).isEqualTo(Logger.Level.BASIC);
    }
}
