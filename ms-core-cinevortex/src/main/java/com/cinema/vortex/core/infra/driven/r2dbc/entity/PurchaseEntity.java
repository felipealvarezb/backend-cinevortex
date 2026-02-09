package com.cinema.vortex.core.infra.driven.r2dbc.entity;

import com.cinema.vortex.core.domain.model.PurchaseStatusEnum;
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
@Table("purchases")
public class PurchaseEntity {
    @Id
    private Long id;
    
    @Column("user_id")
    private Long userId;
    
    @Column("movie_id")
    private Long movieId;
    
    @Column("purchase_date")
    private LocalDateTime purchaseDate;
    
    @Column("total_tickets")
    private Integer totalTickets;
    
    @Column("unit_price")
    private BigDecimal unitPrice;
    
    @Column("total_amount")
    private BigDecimal totalAmount;
    
    @Column("status")
    private PurchaseStatusEnum status;
    
    @Column("created_at")
    private LocalDateTime createdAt;
    
    @Column("updated_at")
    private LocalDateTime updatedAt;
}