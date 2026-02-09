package com.cinema.vortex.core.domain.ports.out;

import reactor.core.publisher.Mono;

public interface IUserValidationOutPort {
    Mono<Boolean> validateUser(Long userId);
    Mono<Boolean> validateToken(String token);
    Mono<String> getUserEmailFromToken(String token);
}