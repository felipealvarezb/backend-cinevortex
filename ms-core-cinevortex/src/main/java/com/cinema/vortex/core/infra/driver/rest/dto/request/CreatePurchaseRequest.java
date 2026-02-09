package com.cinema.vortex.core.infra.driver.rest.dto.request;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CreatePurchaseRequest {
    @NotNull(message = "Movie ID is required")
    private Long movieId;
    
    @NotNull(message = "Total tickets is required")
    @Min(value = 1, message = "Must purchase at least 1 ticket")
    private Integer totalTickets;
    
    // Payment data
    @NotBlank(message = "Payment method is required")
    private String paymentMethod; // CREDIT_CARD, DEBIT_CARD, PSE
    
    @NotBlank(message = "Card holder name is required")
    private String cardHolderName;
    
    @NotBlank(message = "Card last four digits is required")
    @Pattern(regexp = "\\d{4}", message = "Must be 4 digits")
    private String cardLastFourDigits;
    
    private String cardType; // Visa, Mastercard, etc.
}