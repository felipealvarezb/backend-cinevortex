package com.cinema.vortex.core.infra.driven.r2dbc.repository;

import com.cinema.vortex.core.infra.driven.r2dbc.entity.PaymentEntity;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Mono;

@Repository
public interface IPaymentEntityRepository extends ReactiveCrudRepository<PaymentEntity, Long> {
    Mono<PaymentEntity> findByPurchaseId(Long purchaseId);
    Mono<PaymentEntity> findByTransactionId(String transactionId);
}