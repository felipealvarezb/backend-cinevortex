package com.cinema.vortex.core.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TicketModel {
    private Long id;
    private Long purchaseId;
    private String ticketNumber;
    private String seatNumber;
    private TicketStatusEnum status;
    private String qrCode;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}