package com.cinema.vortex.core.domain.ports.out;

import com.cinema.vortex.core.domain.model.PurchaseModel;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface IPurchaseOutPort {
    Mono<PurchaseModel> save(PurchaseModel purchase);
    Mono<PurchaseModel> findById(Long id);
    Flux<PurchaseModel> findByUserId(Long userId);
    Flux<PurchaseModel> findByMovieId(Long movieId);
    Flux<PurchaseModel> findAll();
    Mono<Void> deleteById(Long id);
}