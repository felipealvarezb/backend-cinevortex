package com.cinema.vortex.core.infra.driver.rest.dto.response;

import com.cinema.vortex.core.domain.model.PurchaseStatusEnum;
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
public class PurchaseResponse {
    private Long id;
    private Long userId;
    private Long movieId;
    private LocalDateTime purchaseDate;
    private Integer totalTickets;
    private BigDecimal unitPrice;
    private BigDecimal totalAmount;
    private PurchaseStatusEnum status;
    private LocalDateTime createdAt;
}