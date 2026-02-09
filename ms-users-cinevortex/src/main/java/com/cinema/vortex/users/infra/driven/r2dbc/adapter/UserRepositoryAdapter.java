package com.cinema.vortex.users.infra.driven.r2dbc.adapter;

import com.cinema.vortex.users.domain.model.UserModel;
import com.cinema.vortex.users.infra.driven.r2dbc.mapper.IUserEntityMapper;
import com.cinema.vortex.users.infra.driven.r2dbc.repository.IUserEntityRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Component
@RequiredArgsConstructor
public class UserRepositoryAdapter {

    private final IUserEntityRepository repository;
    private final IUserEntityMapper mapper;

    public Mono<UserModel> save(UserModel user) {
        return Mono.just(user)
                .map(mapper::toEntity)
                .flatMap(repository::save)
                .map(mapper::toModel);
    }

    public Mono<UserModel> findById(Long id) {
        return repository.findById(id)
                .map(mapper::toModel);
    }

    public Mono<UserModel> findByEmail(String email) {
        return repository.findByEmail(email)
                .map(mapper::toModel);
    }

    public Flux<UserModel> findAll() {
        return repository.findAll()
                .map(mapper::toModel);
    }

    public Flux<UserModel> findByRole(com.cinema.vortex.users.domain.model.RoleEnum role) {
        return repository.findByRole(role)
                .map(mapper::toModel);
    }
}