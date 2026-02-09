package com.cinema.vortex.core.application.usecases;

import com.cinema.vortex.core.domain.model.*;
import com.cinema.vortex.core.domain.ports.in.IPurchaseInPort;
import com.cinema.vortex.core.domain.ports.out.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class PurchaseUseCaseImpl implements IPurchaseInPort {

    private final IPurchaseOutPort purchaseOutPort;
    private final IMovieOutPort movieOutPort;
    private final ITicketOutPort ticketOutPort;
    private final IPaymentOutPort paymentOutPort;
    
    private static final BigDecimal UNIT_PRICE = new BigDecimal("15000.00");

    @Override
    @Transactional
    public Mono<PurchaseModel> createPurchase(PurchaseModel purchase) {
        // Guardar datos de pago antes de perderlos
        String paymentMethod = purchase.getPaymentMethod();
        String cardHolderName = purchase.getCardHolderName();
        String cardLastFourDigits = purchase.getCardLastFourDigits();
        String cardType = purchase.getCardType();
        
        return validateMovie(purchase.getMovieId())
                .flatMap(movie -> createPendingPurchase(purchase))
                .flatMap(savedPurchase -> {
                    // Restaurar datos de pago
                    savedPurchase.setPaymentMethod(paymentMethod);
                    savedPurchase.setCardHolderName(cardHolderName);
                    savedPurchase.setCardLastFourDigits(cardLastFourDigits);
                    savedPurchase.setCardType(cardType);
                    return processPayment(savedPurchase);
                })
                .flatMap(this::generateTickets)
                .flatMap(this::confirmPurchase);
    }

    private Mono<MovieModel> validateMovie(Long movieId) {
        return movieOutPort.findById(movieId)
                .filter(movie -> movie.getStatus() == MovieStatusEnum.ACTIVE)
                .switchIfEmpty(Mono.error(new RuntimeException("Movie not available")));
    }

    private Mono<PurchaseModel> createPendingPurchase(PurchaseModel purchase) {
        BigDecimal totalAmount = UNIT_PRICE.multiply(new BigDecimal(purchase.getTotalTickets()));
        
        PurchaseModel newPurchase = PurchaseModel.builder()
                .userId(purchase.getUserId())
                .movieId(purchase.getMovieId())
                .totalTickets(purchase.getTotalTickets())
                .unitPrice(UNIT_PRICE)
                .totalAmount(totalAmount)
                .status(PurchaseStatusEnum.PENDING)
                .purchaseDate(LocalDateTime.now())
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .build();
                
        return purchaseOutPort.save(newPurchase);
    }

    private Mono<PurchaseModel> processPayment(PurchaseModel purchase) {
        // Validar que los datos de pago existan
        if (purchase.getPaymentMethod() == null) {
            return Mono.error(new RuntimeException("Payment method is required"));
        }
        
        PaymentModel payment = PaymentModel.builder()
                .purchaseId(purchase.getId())
                .paymentMethod(PaymentMethodEnum.valueOf(purchase.getPaymentMethod()))
                .cardHolderName(purchase.getCardHolderName())
                .cardLastFourDigits(purchase.getCardLastFourDigits())
                .cardType(purchase.getCardType())
                .amount(purchase.getTotalAmount())
                .status(PaymentStatusEnum.APPROVED)
                .transactionId(UUID.randomUUID().toString())
                .paymentDate(LocalDateTime.now())
                .createdAt(LocalDateTime.now())
                .build();
                
        return paymentOutPort.save(payment)
                .thenReturn(purchase);
    }

    private Mono<PurchaseModel> generateTickets(PurchaseModel purchase) {
        Flux<TicketModel> tickets = Flux.range(0, purchase.getTotalTickets())
                .map(i -> TicketModel.builder()
                        .purchaseId(purchase.getId())
                        .ticketNumber("TKT-" + System.currentTimeMillis() + "-" + i)
                        .status(TicketStatusEnum.VALID)
                        .qrCode("QR-" + purchase.getId() + "-" + i)
                        .createdAt(LocalDateTime.now())
                        .build());
                        
        return ticketOutPort.saveAll(tickets)
                .then(Mono.just(purchase));
    }

    private Mono<PurchaseModel> confirmPurchase(PurchaseModel purchase) {
        purchase.setStatus(PurchaseStatusEnum.CONFIRMED);
        purchase.setUpdatedAt(LocalDateTime.now());
        return purchaseOutPort.save(purchase);
    }

    @Override
    public Mono<PurchaseModel> getPurchaseById(Long id) {
        return purchaseOutPort.findById(id);
    }

    @Override
    public Flux<PurchaseModel> getPurchasesByUserId(Long userId) {
        return purchaseOutPort.findByUserId(userId);
    }

    @Override
    public Flux<PurchaseModel> getPurchasesByMovieId(Long movieId) {
        return purchaseOutPort.findByMovieId(movieId);
    }

    @Override
    public Flux<PurchaseModel> getAllPurchases() {
        return purchaseOutPort.findAll();
    }

    @Override
    public Mono<PurchaseModel> confirmPurchase(Long id) {
        return purchaseOutPort.findById(id)
                .flatMap(purchase -> {
                    purchase.setStatus(PurchaseStatusEnum.CONFIRMED);
                    purchase.setUpdatedAt(LocalDateTime.now());
                    return purchaseOutPort.save(purchase);
                });
    }

    @Override
    public Mono<Void> cancelPurchase(Long id) {
        return purchaseOutPort.findById(id)
                .flatMap(purchase -> {
                    purchase.setStatus(PurchaseStatusEnum.CANCELLED);
                    purchase.setUpdatedAt(LocalDateTime.now());
                    return purchaseOutPort.save(purchase);
                })
                .then();
    }
}