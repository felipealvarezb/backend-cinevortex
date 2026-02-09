package com.cinema.vortex.users.domain.ports.in;

import reactor.core.publisher.Mono;

public interface IAuthInPort {
    Mono<String> authenticate(String email, String password);
    Mono<Boolean> validateToken(String token);
    Mono<String> getUserEmailFromToken(String token);
}