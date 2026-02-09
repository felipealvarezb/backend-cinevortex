package com.cinema.vortex.core.application.usecases;

import com.cinema.vortex.core.domain.model.TicketModel;
import com.cinema.vortex.core.domain.model.TicketStatusEnum;
import com.cinema.vortex.core.domain.ports.in.ITicketInPort;
import com.cinema.vortex.core.domain.ports.out.ITicketOutPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class TicketUseCaseImpl implements ITicketInPort {

    private final ITicketOutPort ticketOutPort;

    @Override
    public Flux<TicketModel> generateTickets(Long purchaseId, Integer quantity) {
        return Flux.range(0, quantity)
                .map(i -> TicketModel.builder()
                        .purchaseId(purchaseId)
                        .ticketNumber("TKT-" + System.currentTimeMillis() + "-" + i)
                        .status(TicketStatusEnum.VALID)
                        .qrCode("QR-" + purchaseId + "-" + i)
                        .createdAt(LocalDateTime.now())
                        .build())
                .flatMap(ticketOutPort::save);
    }

    @Override
    public Mono<TicketModel> getTicketById(Long id) {
        return ticketOutPort.findById(id);
    }

    @Override
    public Mono<TicketModel> getTicketByNumber(String ticketNumber) {
        return ticketOutPort.findByTicketNumber(ticketNumber);
    }

    @Override
    public Flux<TicketModel> getTicketsByPurchaseId(Long purchaseId) {
        return ticketOutPort.findByPurchaseId(purchaseId);
    }

    @Override
    public Mono<TicketModel> useTicket(String ticketNumber) {
        return ticketOutPort.findByTicketNumber(ticketNumber)
                .flatMap(ticket -> {
                    if (ticket.getStatus() != TicketStatusEnum.VALID) {
                        return Mono.error(new RuntimeException("Ticket is not valid"));
                    }
                    ticket.setStatus(TicketStatusEnum.USED);
                    ticket.setUpdatedAt(LocalDateTime.now());
                    return ticketOutPort.save(ticket);
                });
    }

    @Override
    public Mono<Void> cancelTickets(Long purchaseId) {
        return ticketOutPort.findByPurchaseId(purchaseId)
                .flatMap(ticket -> {
                    ticket.setStatus(TicketStatusEnum.CANCELLED);
                    ticket.setUpdatedAt(LocalDateTime.now());
                    return ticketOutPort.save(ticket);
                })
                .then();
    }
}