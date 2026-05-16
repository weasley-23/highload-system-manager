package com.example.outfitservice.service;

import com.example.outfitservice.client.UserServiceClient;
import com.example.outfitservice.client.WardrobeServiceClient;
import com.example.outfitservice.dto.UserDto;
import com.example.outfitservice.dto.WardrobeItemDto;
import com.example.outfitservice.entity.enums.ItemType;
import com.example.outfitservice.entity.enums.Season;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.cloud.client.circuitbreaker.CircuitBreaker;
import org.springframework.cloud.client.circuitbreaker.CircuitBreakerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.function.Function;
import java.util.function.Supplier;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@SuppressWarnings({"rawtypes", "unchecked"})
class ClientWrapperTest {

    @Mock
    private UserServiceClient userServiceClient;

    @Mock
    private WardrobeServiceClient wardrobeServiceClient;

    @Mock
    private CircuitBreakerFactory circuitBreakerFactory;

    @Mock
    private CircuitBreaker circuitBreaker;

    @Test
    void userWrapper_shouldReturnClientResult() {
        UserDto user = new UserDto(1L, "user@example.com", "Test User");
        when(circuitBreakerFactory.create("user-service")).thenReturn(circuitBreaker);
        when(circuitBreaker.run(any(Supplier.class), any(Function.class)))
                .thenAnswer(invocation -> ((Supplier<UserDto>) invocation.getArgument(0)).get());
        when(userServiceClient.getUserById(1L)).thenReturn(user);

        UserServiceClientWrapper wrapper = new UserServiceClientWrapper(userServiceClient, circuitBreakerFactory);

        UserDto result = wrapper.getUserById(1L);

        assertThat(result).isEqualTo(user);
        verify(circuitBreakerFactory).create("user-service");
        verify(userServiceClient).getUserById(1L);
    }

    @Test
    void userWrapper_shouldThrow503_whenCircuitBreakerFallbackRuns() {
        when(circuitBreakerFactory.create("user-service")).thenReturn(circuitBreaker);
        when(circuitBreaker.run(any(Supplier.class), any(Function.class)))
                .thenAnswer(invocation ->
                        ((Function<Throwable, UserDto>) invocation.getArgument(1)).apply(new RuntimeException("down")));

        UserServiceClientWrapper wrapper = new UserServiceClientWrapper(userServiceClient, circuitBreakerFactory);

        assertThatThrownBy(() -> wrapper.getUserById(1L))
                .isInstanceOfSatisfying(ResponseStatusException.class, exception -> {
                    assertThat(exception.getStatusCode()).isEqualTo(HttpStatus.SERVICE_UNAVAILABLE);
                    assertThat(exception.getReason()).isEqualTo("User-service unavailable (circuit breaker)");
                });
    }

    @Test
    void wardrobeWrapper_shouldReturnClientResult() {
        WardrobeItemDto item = new WardrobeItemDto(
                10L, ItemType.SHIRT, "Nike", "Blue", Season.SUMMER, "image.jpg", 1L
        );
        when(circuitBreakerFactory.create("wardrobe-service")).thenReturn(circuitBreaker);
        when(circuitBreaker.run(any(Supplier.class), any(Function.class)))
                .thenAnswer(invocation -> ((Supplier<WardrobeItemDto>) invocation.getArgument(0)).get());
        when(wardrobeServiceClient.getItemById(10L)).thenReturn(item);

        WardrobeServiceClientWrapper wrapper = new WardrobeServiceClientWrapper(wardrobeServiceClient, circuitBreakerFactory);

        WardrobeItemDto result = wrapper.getItemById(10L);

        assertThat(result).isEqualTo(item);
        verify(circuitBreakerFactory).create("wardrobe-service");
        verify(wardrobeServiceClient).getItemById(10L);
    }

    @Test
    void wardrobeWrapper_shouldThrow503_whenCircuitBreakerFallbackRuns() {
        when(circuitBreakerFactory.create("wardrobe-service")).thenReturn(circuitBreaker);
        when(circuitBreaker.run(any(Supplier.class), any(Function.class)))
                .thenAnswer(invocation ->
                        ((Function<Throwable, WardrobeItemDto>) invocation.getArgument(1)).apply(new RuntimeException("down")));

        WardrobeServiceClientWrapper wrapper = new WardrobeServiceClientWrapper(wardrobeServiceClient, circuitBreakerFactory);

        assertThatThrownBy(() -> wrapper.getItemById(10L))
                .isInstanceOfSatisfying(ResponseStatusException.class, exception -> {
                    assertThat(exception.getStatusCode()).isEqualTo(HttpStatus.SERVICE_UNAVAILABLE);
                    assertThat(exception.getReason()).isEqualTo("Wardrobe-service unavailable (circuit breaker)");
                });
    }
}
