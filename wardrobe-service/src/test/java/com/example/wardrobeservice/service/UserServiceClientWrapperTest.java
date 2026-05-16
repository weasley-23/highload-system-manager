package com.example.wardrobeservice.service;

import com.example.wardrobeservice.client.UserServiceClient;
import com.example.wardrobeservice.dto.UserDto;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.server.ResponseStatusException;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserServiceClientWrapperTest {

    @Mock
    private UserServiceClient userServiceClient;

    @Test
    void getUserById_shouldDelegateToClient() {
        UserDto user = new UserDto(1L, "user@example.com", "Test User");
        when(userServiceClient.getUserById(1L)).thenReturn(Mono.just(user));
        UserServiceClientWrapper wrapper = new UserServiceClientWrapper(userServiceClient);

        StepVerifier.create(wrapper.getUserById(1L))
                .expectNext(user)
                .verifyComplete();

        verify(userServiceClient).getUserById(1L);
    }

    @Test
    void fallback_shouldReturnServiceUnavailableError() {
        UserServiceClientWrapper wrapper = new UserServiceClientWrapper(userServiceClient);

        Mono<UserDto> fallback = ReflectionTestUtils.invokeMethod(
                wrapper,
                "getUserByIdFallback",
                1L,
                new RuntimeException("down")
        );

        StepVerifier.create(fallback)
                .expectErrorSatisfies(error -> {
                    assertThat(error).isInstanceOf(ResponseStatusException.class);
                    ResponseStatusException exception = (ResponseStatusException) error;
                    assertThat(exception.getStatusCode()).isEqualTo(HttpStatus.SERVICE_UNAVAILABLE);
                    assertThat(exception.getReason())
                            .isEqualTo("User service is currently unavailable. Please try again later.");
                })
                .verify();
    }
}
