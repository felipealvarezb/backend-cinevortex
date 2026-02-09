package com.cinema.vortex.core.infra.driven.r2dbc.repository;

import com.cinema.vortex.core.infra.driven.r2dbc.entity.TicketEntity;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Repository
public interface ITicketEntityRepository extends ReactiveCrudRepository<TicketEntity, Long> {
    Mono<TicketEntity> findByTicketNumber(String ticketNumber);
    Flux<TicketEntity> findByPurchaseId(Long purchaseId);
    Mono<Void> deleteByPurchaseId(Long purchaseId);
}