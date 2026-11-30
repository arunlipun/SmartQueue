package com.orderservice.dto.request;

public record StockReservationRequest(
        String orderId,
        Long menuItemId,
        Integer quantity
) {}