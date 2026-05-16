package com.example.outfitservice.exception;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import static org.assertj.core.api.Assertions.assertThat;

class GlobalExceptionHandlerTest {

    private final GlobalExceptionHandler handler = new GlobalExceptionHandler();

    @Test
    void handleResponseStatusException_shouldUseStatusAndReason() {
        var response = handler.handleResponseStatusException(
                new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "User-service unavailable")
        );

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.SERVICE_UNAVAILABLE);
        assertThat(response.getBody()).isEqualTo("User-service unavailable");
    }

    @Test
    void handleNotFoundException_shouldReturn404() {
        var response = handler.handleNotFoundException(new NotFoundException("Outfit not found"));

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        assertThat(response.getBody()).isEqualTo("Outfit not found");
    }

    @Test
    void handleIllegalArgumentException_shouldReturn400() {
        var response = handler.handleIllegalArgumentException(new IllegalArgumentException("Bad outfit"));

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(response.getBody()).isEqualTo("Bad outfit");
    }

    @Test
    void handleGenericException_shouldReturn500() {
        var response = handler.handleGenericException(new RuntimeException("Unexpected"));

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.INTERNAL_SERVER_ERROR);
        assertThat(response.getBody()).isEqualTo("Internal server error");
    }
}
