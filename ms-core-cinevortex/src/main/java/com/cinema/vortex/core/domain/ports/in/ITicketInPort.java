package com.cinema.vortex.core.domain.ports.in;

import com.cinema.vortex.core.domain.model.TicketModel;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface ITicketInPort {
    Flux<TicketModel> generateTickets(Long purchaseId, Integer quantity);
    Mono<TicketModel> getTicketById(Long id);
    Mono<TicketModel> getTicketByNumber(String ticketNumber);
    Flux<TicketModel> getTicketsByPurchaseId(Long purchaseId);
    Mono<TicketModel> useTicket(String ticketNumber);
    Mono<Void> cancelTickets(Long purchaseId);
}