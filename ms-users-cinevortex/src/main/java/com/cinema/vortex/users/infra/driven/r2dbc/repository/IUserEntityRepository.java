package com.cinema.vortex.users.infra.driven.r2dbc.repository;

import com.cinema.vortex.users.domain.model.RoleEnum;
import com.cinema.vortex.users.infra.driven.r2dbc.entity.UserEntity;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Repository
public interface IUserEntityRepository extends ReactiveCrudRepository<UserEntity, Long> {
    Mono<UserEntity> findByEmail(String email);
    Flux<UserEntity> findByRole(RoleEnum role);
}