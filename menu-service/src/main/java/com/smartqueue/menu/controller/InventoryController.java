
package com.smartqueue.menu.controller;

import com.smartqueue.menu.dto.request.StockReleaseRequest;
import com.smartqueue.menu.dto.request.StockReservationRequest;
import com.smartqueue.menu.dto.response.StockReservationResponse;
import com.smartqueue.menu.service.InventoryService;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/inventory")
@RequiredArgsConstructor
@Validated
public class InventoryController {

    private final InventoryService inventoryService;

    // 1. RESERVE STOCK
    @PostMapping("/reserve")
    public ResponseEntity<StockReservationResponse> reserveStock(
            @Valid @RequestBody StockReservationRequest request) {

        return ResponseEntity.ok(
                inventoryService.reserveStock(request)
        );
    }

    // 2. CONFIRM RESERVATION
    @PostMapping("/confirm/{orderId}/{menuItemId}")
    public ResponseEntity<StockReservationResponse> confirmReservation(
            @PathVariable @NotBlank String orderId,
            @PathVariable @Positive Long menuItemId) {

        return ResponseEntity.ok(
                inventoryService.confirmReservation(orderId, menuItemId)
        );
    }

    // 3. RELEASE RESERVED STOCK
    @PostMapping("/release")
    public ResponseEntity<StockReservationResponse> releaseStock(
            @Valid @RequestBody StockReleaseRequest request) {

        return ResponseEntity.ok(
                inventoryService.releaseStock(request)
        );
    }

    // 4. GET RESERVATIONS BY ORDER ID
    @GetMapping("/orders/{orderId}")
    public ResponseEntity<List<StockReservationResponse>>
    getReservationsByOrderId(
            @PathVariable @NotBlank String orderId) {

        return ResponseEntity.ok(
                inventoryService.getReservationsByOrderId(orderId)
        );
    }

    // 5. ADD STOCK
    @PatchMapping("/items/{menuItemId}/stock")
    @PreAuthorize("hasRole('ADMIN)")
    public ResponseEntity<Void> addStock(
            @PathVariable @Positive Long menuItemId,
            @RequestParam @Positive Integer quantity) {

        inventoryService.addStock(menuItemId, quantity);

        return ResponseEntity.noContent().build();
    }

    //6.reserved release order and patch
    @PatchMapping("/reservations/{orderId}/{menuItemId}/quantity")
    public ResponseEntity<StockReservationResponse> updateQuantity(
            @PathVariable String orderId,
            @PathVariable Long menuItemId,
            @RequestParam @Positive Integer quantity) {

        return ResponseEntity.ok(
                inventoryService.updateReservedQuantity(
                        orderId, menuItemId, quantity
                )
        );
    }
}
