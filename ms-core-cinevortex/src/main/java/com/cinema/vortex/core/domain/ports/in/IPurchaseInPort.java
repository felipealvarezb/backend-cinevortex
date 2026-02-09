package com.cinema.vortex.core.domain.ports.in;

import com.cinema.vortex.core.domain.model.PurchaseModel;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface IPurchaseInPort {
    Mono<PurchaseModel> createPurchase(PurchaseModel purchase);
    Mono<PurchaseModel> getPurchaseById(Long id);
    Flux<PurchaseModel> getPurchasesByUserId(Long userId);
    Flux<PurchaseModel> getPurchasesByMovieId(Long movieId);
    Flux<PurchaseModel> getAllPurchases();
    Mono<PurchaseModel> confirmPurchase(Long id);
    Mono<Void> cancelPurchase(Long id);
}