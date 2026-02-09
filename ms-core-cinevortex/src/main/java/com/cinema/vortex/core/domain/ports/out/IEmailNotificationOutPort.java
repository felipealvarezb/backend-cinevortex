package com.cinema.vortex.core.domain.ports.out;

import com.cinema.vortex.core.domain.model.PurchaseModel;
import reactor.core.publisher.Mono;

public interface IEmailNotificationOutPort {
    Mono<Void> sendPurchaseConfirmation(String email, PurchaseModel purchase);
    Mono<Void> sendTicketDetails(String email, String ticketNumbers);
}