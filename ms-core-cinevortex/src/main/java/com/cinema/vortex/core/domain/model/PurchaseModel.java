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
public class PurchaseModel {
    private Long id;
    private Long userId;
    private Long movieId;
    private LocalDateTime purchaseDate;
    private Integer totalTickets;
    private BigDecimal unitPrice;
    private BigDecimal totalAmount;
    private PurchaseStatusEnum status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    
    // Payment data (transient - not persisted in purchase table)
    private String paymentMethod;
    private String cardHolderName;
    private String cardLastFourDigits;
    private String cardType;
}