package com.example.outfitservice.service;

import com.example.outfitservice.client.UserServiceClient;
import com.example.outfitservice.dto.UserDto;
import lombok.RequiredArgsConstructor;
import org.springframework.cloud.client.circuitbreaker.CircuitBreakerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
@RequiredArgsConstructor
public class UserServiceClientWrapper {

    private final UserServiceClient client;
    private final CircuitBreakerFactory<?, ?> circuitBreakerFactory;

    public UserDto getUserById(Long id) {
        return circuitBreakerFactory
                .create("user-service")
                .run(
                        () -> client.getUserById(id),
                        throwable -> {
                            throw new ResponseStatusException(
                                    HttpStatus.SERVICE_UNAVAILABLE,
                                    "User-service unavailable (circuit breaker)",
                                    throwable
                            );
                        }
                );
    }
}


