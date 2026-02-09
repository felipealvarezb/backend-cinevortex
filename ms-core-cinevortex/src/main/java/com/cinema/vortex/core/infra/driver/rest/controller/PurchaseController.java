package com.cinema.vortex.core.infra.driver.rest.controller;

import com.cinema.vortex.core.domain.ports.in.IPurchaseInPort;
import com.cinema.vortex.core.domain.ports.in.ITicketInPort;
import com.cinema.vortex.core.infra.driver.rest.dto.request.CreatePurchaseRequest;
import com.cinema.vortex.core.infra.driver.rest.dto.response.PurchaseResponse;
import com.cinema.vortex.core.infra.driver.rest.dto.response.TicketResponse;
import com.cinema.vortex.core.infra.driver.rest.mapper.IPurchaseRestMapper;
import com.cinema.vortex.core.infra.driver.rest.mapper.ITicketRestMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/purchases")
@RequiredArgsConstructor
public class PurchaseController {

    private final IPurchaseInPort purchaseInPort;
    private final ITicketInPort ticketInPort;
    private final IPurchaseRestMapper mapper;
    private final ITicketRestMapper ticketMapper;

    @PostMapping
    public Mono<ResponseEntity<PurchaseResponse>> createPurchase(
            @Valid @RequestBody CreatePurchaseRequest request,
            Authentication authentication) {
        
        // Extraer userId del token JWT
        Jwt jwt = (Jwt) authentication.getPrincipal();
        Long userId = jwt.getClaim("userId");
        
        if (userId == null) {
            userId = 1L; // Fallback temporal
        }
        
        var purchaseModel = mapper.toModel(request);
        purchaseModel.setUserId(userId);
        
        return purchaseInPort.createPurchase(purchaseModel)
                .map(mapper::toResponse)
                .map(response -> ResponseEntity.status(HttpStatus.CREATED).body(response))
                .onErrorResume(e -> {
                    e.printStackTrace();
                    return Mono.just(ResponseEntity.badRequest().build());
                });
    }

    @GetMapping("/{id}")
    public Mono<ResponseEntity<PurchaseResponse>> getPurchaseById(@PathVariable Long id) {
        return purchaseInPort.getPurchaseById(id)
                .map(mapper::toResponse)
                .map(ResponseEntity::ok)
                .defaultIfEmpty(ResponseEntity.notFound().build());
    }

    @GetMapping("/user/{userId}")
    public Flux<PurchaseResponse> getPurchasesByUserId(@PathVariable Long userId) {
        return purchaseInPort.getPurchasesByUserId(userId)
                .map(mapper::toResponse);
    }

    @GetMapping("/movie/{movieId}")
    public Flux<PurchaseResponse> getPurchasesByMovieId(@PathVariable Long movieId) {
        return purchaseInPort.getPurchasesByMovieId(movieId)
                .map(mapper::toResponse);
    }

    @GetMapping("/{purchaseId}/tickets")
    public Flux<TicketResponse> getTicketsByPurchaseId(@PathVariable Long purchaseId) {
        return ticketInPort.getTicketsByPurchaseId(purchaseId)
                .map(ticketMapper::toResponse);
    }
}