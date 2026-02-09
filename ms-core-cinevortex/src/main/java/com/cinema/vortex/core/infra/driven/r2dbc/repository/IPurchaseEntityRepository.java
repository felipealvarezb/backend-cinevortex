package com.cinema.vortex.core.infra.driven.r2dbc.repository;

import com.cinema.vortex.core.infra.driven.r2dbc.entity.PurchaseEntity;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;

@Repository
public interface IPurchaseEntityRepository extends ReactiveCrudRepository<PurchaseEntity, Long> {
    Flux<PurchaseEntity> findByUserId(Long userId);
    Flux<PurchaseEntity> findByMovieId(Long movieId);
}