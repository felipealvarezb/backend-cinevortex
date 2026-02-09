package com.cinema.vortex.core.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PaymentModel {
    private Long id;
    private Long purchaseId;
    private PaymentMethodEnum paymentMethod;
    private String cardHolderName;
    private String cardLastFourDigits;
    private String cardType;
    private LocalDateTime paymentDate;
    private BigDecimal amount;
    private PaymentStatusEnum status;
    private String transactionId;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}