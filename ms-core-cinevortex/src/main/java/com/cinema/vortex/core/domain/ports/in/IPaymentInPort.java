package com.cinema.vortex.core.domain.ports.in;

import com.cinema.vortex.core.domain.model.PaymentModel;
import reactor.core.publisher.Mono;

public interface IPaymentInPort {
    Mono<PaymentModel> processPayment(PaymentModel payment);
    Mono<PaymentModel> getPaymentById(Long id);
    Mono<PaymentModel> getPaymentByPurchaseId(Long purchaseId);
    Mono<PaymentModel> approvePayment(Long id);
    Mono<PaymentModel> rejectPayment(Long id);
}