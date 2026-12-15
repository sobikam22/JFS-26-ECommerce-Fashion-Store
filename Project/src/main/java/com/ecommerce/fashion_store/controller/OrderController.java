package com.ecommerce.fashion_store.controller;

import com.ecommerce.fashion_store.dto.OrderRequestDTO;
import com.ecommerce.fashion_store.dto.OrderResponseDTO;
import com.ecommerce.fashion_store.dto.OrderStatusUpdateDTO;
import com.ecommerce.fashion_store.service.OrderService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/orders")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @PostMapping
    public ResponseEntity<OrderResponseDTO> createOrder(@Valid @RequestBody OrderRequestDTO requestDTO) {
        return ResponseEntity.status(HttpStatus.CREATED).body(orderService.createOrder(requestDTO));
    }

    @GetMapping("/{id}")
    public ResponseEntity<OrderResponseDTO> getOrderById(@PathVariable Long id) {
        return ResponseEntity.ok(orderService.getOrderById(id));
    }

    // GET /api/v1/orders  or  GET /api/v1/orders?customerEmail=asha@example.com
    @GetMapping
    public ResponseEntity<List<OrderResponseDTO>> getOrders(@RequestParam(required = false) String customerEmail) {
        return ResponseEntity.ok(orderService.getOrders(customerEmail));
    }

    // PATCH because only one field of the order changes. Body: {"status":"SHIPPED"}
    @PatchMapping("/{id}/status")
    public ResponseEntity<OrderResponseDTO> updateStatus(@PathVariable Long id,
                                                         @Valid @RequestBody OrderStatusUpdateDTO request) {
        return ResponseEntity.ok(orderService.updateOrderStatus(id, request));
    }
}
