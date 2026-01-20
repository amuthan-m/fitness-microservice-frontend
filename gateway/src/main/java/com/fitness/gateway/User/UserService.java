package com.fitness.gateway.User;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import reactor.core.publisher.Mono;

@Service
@Slf4j
@RequiredArgsConstructor
public class UserService {
    private final WebClient userServiceWebClient;

    public Mono<Boolean> validateUser(String userId) {
        log.info("Calling User Validation API for userId: {}", userId);
        return userServiceWebClient.get()
                .uri("/api/users/{userId}/validate", userId)
                .retrieve()
                .bodyToMono(Boolean.class)
                .onErrorResume(WebClientResponseException.class, ex -> {
                    if (ex.getStatusCode() == HttpStatus.NOT_FOUND) {
                        return Mono.error(  new RuntimeException("User Not Found" + userId));
                    } else if (ex.getStatusCode() == HttpStatus.BAD_REQUEST) {
                        return Mono.error(  new RuntimeException("Bad Request" + userId));
                    }
                    return Mono.error(new RuntimeException("UnExcepted error" + ex.getMessage()));
                });
    }

    public Mono<UserResponse> registerUser(RegisterRequest request) {
        log.info("Calling User Registeration API for email: {}", request.getEmail());
        return userServiceWebClient.post()
                .uri("/api/users/register")
                .bodyValue(request)
                .retrieve()
                .bodyToMono(UserResponse.class)
                .onErrorResume(WebClientResponseException.class, ex -> {
                    if (ex.getStatusCode() == HttpStatus.INTERNAL_SERVER_ERROR) {
                        return Mono.error(  new RuntimeException("Internal server error " + ex.getMessage()));
                    } else if (ex.getStatusCode() == HttpStatus.BAD_REQUEST) {
                        return Mono.error(  new RuntimeException("Bad Request" + ex.getMessage()));
                    }
                    return Mono.error(new RuntimeException("UnExcepted error" + ex.getMessage()));
                });

    }
}