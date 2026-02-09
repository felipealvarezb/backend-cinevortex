package com.cinema.vortex.core.infra.driven.r2dbc.adapter;

import com.cinema.vortex.core.domain.model.TicketModel;
import com.cinema.vortex.core.domain.ports.out.ITicketOutPort;
import com.cinema.vortex.core.infra.driven.r2dbc.mapper.ITicketEntityMapper;
import com.cinema.vortex.core.infra.driven.r2dbc.repository.ITicketEntityRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Component
@RequiredArgsConstructor
public class TicketRepositoryAdapter implements ITicketOutPort {

    private final ITicketEntityRepository repository;
    private final ITicketEntityMapper mapper;

    @Override
    public Mono<TicketModel> save(TicketModel ticket) {
        return Mono.just(ticket)
                .map(mapper::toEntity)
                .flatMap(repository::save)
                .map(mapper::toModel);
    }

    @Override
    public Mono<TicketModel> findById(Long id) {
        return repository.findById(id)
                .map(mapper::toModel);
    }

    @Override
    public Mono<TicketModel> findByTicketNumber(String ticketNumber) {
        return repository.findByTicketNumber(ticketNumber)
                .map(mapper::toModel);
    }

    @Override
    public Flux<TicketModel> findByPurchaseId(Long purchaseId) {
        return repository.findByPurchaseId(purchaseId)
                .map(mapper::toModel);
    }

    @Override
    public Flux<TicketModel> saveAll(Flux<TicketModel> tickets) {
        return tickets
                .map(mapper::toEntity)
                .collectList()
                .flatMapMany(repository::saveAll)
                .map(mapper::toModel);
    }

    @Override
    public Mono<Void> deleteByPurchaseId(Long purchaseId) {
        return repository.deleteByPurchaseId(purchaseId);
    }
}