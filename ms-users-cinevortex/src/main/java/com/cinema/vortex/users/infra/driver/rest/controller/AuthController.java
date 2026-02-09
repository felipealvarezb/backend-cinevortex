package com.cinema.vortex.users.infra.driver.rest.controller;

import com.cinema.vortex.users.domain.ports.in.IAuthInPort;
import com.cinema.vortex.users.infra.driver.rest.dto.request.LoginRequest;
import com.cinema.vortex.users.infra.driver.rest.dto.response.AuthResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.log4j.Log4j2;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@Log4j2
public class AuthController {

    private final IAuthInPort authInPort;

    @PostMapping("/login")
    public Mono<ResponseEntity<AuthResponse>> login(@Valid @RequestBody LoginRequest request) {
        log.info("Login attempt for email: {}", request.getEmail());
        return authInPort.authenticate(request.getEmail(), request.getPassword())
                .map(token -> AuthResponse.builder()
                        .token(token)
                        .type("Bearer")
                        .email(request.getEmail())
                        .build())
                .map(ResponseEntity::ok)
                .onErrorReturn(ResponseEntity.badRequest().build());
    }

    @PostMapping("/validate")
    public Mono<ResponseEntity<Boolean>> validateToken(@RequestParam String token) {
        return authInPort.validateToken(token)
                .map(ResponseEntity::ok)
                .onErrorReturn(ResponseEntity.badRequest().body(false));
    }
}