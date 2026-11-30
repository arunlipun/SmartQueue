
package com.orderservice.client;

import com.orderservice.dto.request.StockReleaseRequest;
import com.orderservice.dto.request.StockReservationRequest;
import com.orderservice.dto.response.MenuItemResponse;
import com.orderservice.dto.response.StockReservationResponse;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

@FeignClient(name = "menu-service")
public interface MenuClient {

    @GetMapping("/api/v1/menu/{id}")
    MenuItemResponse getMenuItem(@PathVariable("id") Long id);

    @PostMapping("/api/v1/inventory/reserve")
    StockReservationResponse reserveStock(
            @RequestBody StockReservationRequest request
    );

    @PostMapping("/api/v1/inventory/confirm/{orderId}/{menuItemId}")
    StockReservationResponse confirmReservation(
            @PathVariable("orderId") String orderId,
            @PathVariable("menuItemId") Long menuItemId
    );

    @PostMapping("/api/v1/inventory/release")
    StockReservationResponse releaseStock(
            @RequestBody StockReleaseRequest request
    );

    @PatchMapping(
            "/api/v1/inventory/reservations/{orderId}/{menuItemId}/quantity"
    )
    StockReservationResponse updateQuantity(
            @PathVariable("orderId") String orderId,
            @PathVariable("menuItemId") Long menuItemId,
            @RequestParam("quantity") Integer quantity
    );
}
