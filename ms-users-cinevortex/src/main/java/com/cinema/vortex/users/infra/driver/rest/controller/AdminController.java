package com.cinema.vortex.users.infra.driver.rest.controller;

import com.cinema.vortex.users.domain.ports.in.IUserInPort;
import com.cinema.vortex.users.infra.driver.rest.dto.response.UserResponse;
import com.cinema.vortex.users.infra.driver.rest.mapper.IUserRestMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api/admin/users")
@RequiredArgsConstructor
public class AdminController {

    private final IUserInPort userInPort;
    private final IUserRestMapper mapper;

    @GetMapping
    public Flux<UserResponse> getAllUsers() {
        return userInPort.getAllUsers()
                .map(mapper::toResponse);
    }

    @PutMapping("/{id}/deactivate")
    public Mono<ResponseEntity<Void>> deactivateUser(@PathVariable Long id) {
        return userInPort.deactivateUser(id)
                .then(Mono.just(ResponseEntity.ok().<Void>build()))
                .onErrorReturn(ResponseEntity.notFound().build());
    }
}