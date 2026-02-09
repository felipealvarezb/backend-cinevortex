package com.cinema.vortex.core.infra.driven.r2dbc.adapter;

import com.cinema.vortex.core.domain.model.PurchaseModel;
import com.cinema.vortex.core.domain.ports.out.IPurchaseOutPort;
import com.cinema.vortex.core.infra.driven.r2dbc.mapper.IPurchaseEntityMapper;
import com.cinema.vortex.core.infra.driven.r2dbc.repository.IPurchaseEntityRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Component
@RequiredArgsConstructor
public class PurchaseRepositoryAdapter implements IPurchaseOutPort {

    private final IPurchaseEntityRepository repository;
    private final IPurchaseEntityMapper mapper;

    @Override
    public Mono<PurchaseModel> save(PurchaseModel purchase) {
        return Mono.just(purchase)
                .map(mapper::toEntity)
                .flatMap(repository::save)
                .map(mapper::toModel);
    }

    @Override
    public Mono<PurchaseModel> findById(Long id) {
        return repository.findById(id)
                .map(mapper::toModel);
    }

    @Override
    public Flux<PurchaseModel> findByUserId(Long userId) {
        return repository.findByUserId(userId)
                .map(mapper::toModel);
    }

    @Override
    public Flux<PurchaseModel> findByMovieId(Long movieId) {
        return repository.findByMovieId(movieId)
                .map(mapper::toModel);
    }

    @Override
    public Flux<PurchaseModel> findAll() {
        return repository.findAll()
                .map(mapper::toModel);
    }

    @Override
    public Mono<Void> deleteById(Long id) {
        return repository.deleteById(id);
    }
}