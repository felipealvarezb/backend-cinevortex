package com.cinema.vortex.core.domain.ports.out;

import com.cinema.vortex.core.domain.model.TicketModel;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface ITicketOutPort {
    Mono<TicketModel> save(TicketModel ticket);
    Mono<TicketModel> findById(Long id);
    Mono<TicketModel> findByTicketNumber(String ticketNumber);
    Flux<TicketModel> findByPurchaseId(Long purchaseId);
    Flux<TicketModel> saveAll(Flux<TicketModel> tickets);
    Mono<Void> deleteByPurchaseId(Long purchaseId);
}