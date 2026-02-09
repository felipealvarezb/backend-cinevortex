package com.cinema.vortex.core.domain.ports.out;

import com.cinema.vortex.core.domain.model.PaymentModel;
import reactor.core.publisher.Mono;

public interface IPaymentOutPort {
    Mono<PaymentModel> save(PaymentModel payment);
    Mono<PaymentModel> findById(Long id);
    Mono<PaymentModel> findByPurchaseId(Long purchaseId);
    Mono<PaymentModel> findByTransactionId(String transactionId);
}