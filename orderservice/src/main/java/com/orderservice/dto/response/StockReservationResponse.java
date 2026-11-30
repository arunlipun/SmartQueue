package com.orderservice.dto.response;

public record StockReservationResponse(
        Long reservationId,
        String orderId,
        Long menuItemId,
        Integer quantity,
        String status
) {}