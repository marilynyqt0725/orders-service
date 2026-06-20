package com.relatosdepapel.orders.controller;

import com.relatosdepapel.orders.dto.OrderRequest;
import com.relatosdepapel.orders.dto.OrderResponse;
import com.relatosdepapel.orders.service.OrderService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/orders")
public class OrderController {

    private final OrderService service;

    public OrderController(OrderService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<OrderResponse> createOrder(
            @RequestHeader(value = "X-User-Email", required = false) String customerEmail,
            @RequestHeader(value = "X-User-Id") String headerUserId,
            @Valid @RequestBody OrderRequest request) {
        if (!headerUserId.equals(request.getUserId())) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        return ResponseEntity.status(HttpStatus.CREATED).body(service.createOrder(request, customerEmail));
    }

    @GetMapping
    public ResponseEntity<List<OrderResponse>> getOrdersByUser(
            @RequestHeader(value = "X-User-Id") String headerUserId,
            @RequestParam String userId) {
        if (!headerUserId.equals(userId)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }
        return ResponseEntity.ok(service.getOrdersByUser(userId));
    }
}
