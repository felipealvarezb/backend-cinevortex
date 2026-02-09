package com.cinema.vortex.core.infra.driven.r2dbc.adapter;

import com.cinema.vortex.core.domain.model.PaymentModel;
import com.cinema.vortex.core.domain.ports.out.IPaymentOutPort;
import com.cinema.vortex.core.infra.driven.r2dbc.mapper.IPaymentEntityMapper;
import com.cinema.vortex.core.infra.driven.r2dbc.repository.IPaymentEntityRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;

@Component
@RequiredArgsConstructor
public class PaymentRepositoryAdapter implements IPaymentOutPort {

    private final IPaymentEntityRepository repository;
    private final IPaymentEntityMapper mapper;

    @Override
    public Mono<PaymentModel> save(PaymentModel payment) {
        return Mono.just(payment)
                .map(mapper::toEntity)
                .flatMap(repository::save)
                .map(mapper::toModel);
    }

    @Override
    public Mono<PaymentModel> findById(Long id) {
        return repository.findById(id)
                .map(mapper::toModel);
    }

    @Override
    public Mono<PaymentModel> findByPurchaseId(Long purchaseId) {
        return repository.findByPurchaseId(purchaseId)
                .map(mapper::toModel);
    }

    @Override
    public Mono<PaymentModel> findByTransactionId(String transactionId) {
        return repository.findByTransactionId(transactionId)
                .map(mapper::toModel);
    }
}