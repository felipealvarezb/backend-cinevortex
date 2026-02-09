package com.cinema.vortex.core.infra.driven.r2dbc.entity;

import com.cinema.vortex.core.domain.model.TicketStatusEnum;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Column;
import org.springframework.data.relational.core.mapping.Table;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Table("tickets")
public class TicketEntity {
    @Id
    private Long id;
    
    @Column("purchase_id")
    private Long purchaseId;
    
    @Column("ticket_number")
    private String ticketNumber;
    
    @Column("seat_number")
    private String seatNumber;
    
    @Column("status")
    private TicketStatusEnum status;
    
    @Column("qr_code")
    private String qrCode;
    
    @Column("created_at")
    private LocalDateTime createdAt;
    
    @Column("updated_at")
    private LocalDateTime updatedAt;
}