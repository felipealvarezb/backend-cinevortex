package com.cinema.vortex.core.infra.driven.r2dbc.entity;

import com.cinema.vortex.core.domain.model.PaymentMethodEnum;
import com.cinema.vortex.core.domain.model.PaymentStatusEnum;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Table("payments")
public class PaymentEntity {
    @Id
    private Long id;
    
    @Column("purchase_id")
    private Long purchaseId;
    
    @Column("payment_method")
    private PaymentMethodEnum paymentMethod;
    
    @Column("card_holder_name")
    private String cardHolderName;
    
    @Column("card_last_four_digits")
    private String cardLastFourDigits;
    
    @Column("card_type")
    private String cardType;
    
    @Column("payment_date")
    private LocalDateTime paymentDate;
    
    @Column("amount")
    private BigDecimal amount;
    
    @Column("status")
    private PaymentStatusEnum status;
    
    @Column("transaction_id")
    private String transactionId;
    
    @Column("created_at")
    private LocalDateTime createdAt;
    
    @Column("updated_at")
    private LocalDateTime updatedAt;
}