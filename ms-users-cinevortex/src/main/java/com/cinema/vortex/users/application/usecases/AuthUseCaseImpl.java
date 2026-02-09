package com.cinema.vortex.users.application.usecases;

import com.cinema.vortex.users.domain.model.StatusEnum;
import com.cinema.vortex.users.domain.ports.in.IAuthInPort;
import com.cinema.vortex.users.infra.driven.r2dbc.adapter.UserRepositoryAdapter;
import com.cinema.vortex.users.infra.driver.rest.security.util.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class AuthUseCaseImpl implements IAuthInPort {

    private final UserRepositoryAdapter userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    @Override
    public Mono<String> authenticate(String email, String password) {
        return userRepository.findByEmail(email)
                .filter(user -> user.getStatus() == StatusEnum.ACTIVE)
                .filter(user -> passwordEncoder.matches(password, user.getPasswordHash()))
                .flatMap(user -> {
                    user.setLastLogin(LocalDateTime.now());
                    return userRepository.save(user)
                            .map(savedUser -> jwtUtil.generateToken(
                                savedUser.getEmail(), 
                                savedUser.getRole().name(),
                                savedUser.getId()
                            ));
                })
                .switchIfEmpty(Mono.error(new RuntimeException("Invalid credentials")));
    }

    @Override
    public Mono<Boolean> validateToken(String token) {
        return Mono.fromCallable(() -> jwtUtil.validateToken(token));
    }

    @Override
    public Mono<String> getUserEmailFromToken(String token) {
        return Mono.fromCallable(() -> jwtUtil.getEmailFromToken(token));
    }
}