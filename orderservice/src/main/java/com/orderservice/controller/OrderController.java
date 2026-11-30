
package com.orderservice.controller;

import com.orderservice.dto.request.CreateOrderRequest;
import com.orderservice.dto.request.UpdateOrderStatusRequest;
import com.orderservice.dto.response.OrderResponse;
import com.orderservice.service.OrderService;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;

import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/orders")
@RequiredArgsConstructor
@Validated
public class OrderController {

    private final OrderService orderService;

    // 1. CREATE ORDER
    @PostMapping
    @PreAuthorize("hasAnyRole('USER','ADMIN')")
    public ResponseEntity<OrderResponse> createOrder(
            @Valid @RequestBody CreateOrderRequest request) {

        OrderResponse response = orderService.createOrder(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    // 2. GET ORDER BY ID
    @GetMapping("/{orderId}")
    @PreAuthorize("hasAnyRole('ADMIN','USER','KITCHEN')")
    public ResponseEntity<OrderResponse> getOrderById(
            @PathVariable @Positive Long orderId) {

        return ResponseEntity.ok(
                orderService.getOrderById(orderId)
        );
    }

    // 3. GET CUSTOMER ORDERS
    @GetMapping("/customer/{customerId}")
    @PreAuthorize("hasAnyRole('ADMIN','USER','KITCHEN')")
    public ResponseEntity<List<OrderResponse>> getCustomerOrders(
            @PathVariable @Positive Long customerId) {

        return ResponseEntity.ok(
                orderService.getOrdersByCustomer(customerId)
        );
    }

    // 4. GET ALL ORDERS
    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN','KITCHEN')")
    public ResponseEntity<List<OrderResponse>> getAllOrders() {

        return ResponseEntity.ok(
                orderService.getAllOrders()
        );
    }

    // 5. UPDATE ORDER STATUS
    @PatchMapping("/{orderId}/status")
    @PreAuthorize("hasAnyRole('ADMIN','KITCHEN')")
    public ResponseEntity<OrderResponse> updateOrderStatus(
            @PathVariable @Positive Long orderId,
            @Valid @RequestBody UpdateOrderStatusRequest request) {

        return ResponseEntity.ok(
                orderService.updateOrderStatus(orderId, request)
        );
    }

    // 6. CANCEL ORDER
    @PatchMapping("/{orderId}/cancel")
    @PreAuthorize("hasAnyRole('ADMIN','USER')")
    public ResponseEntity<OrderResponse> cancelOrder(
            @PathVariable @Positive Long orderId) {

        return ResponseEntity.ok(
                orderService.cancelOrder(orderId)
        );
    }
}
