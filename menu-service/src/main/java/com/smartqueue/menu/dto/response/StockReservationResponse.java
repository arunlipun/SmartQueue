package com.smartqueue.menu.dto.response;

import com.smartqueue.menu.enums.ReservationStatus;

import java.time.LocalDateTime;

public record StockReservationResponse(

        Long reservationId,
        String orderId,
        Long menuItemId,
        Integer quantity,
        ReservationStatus status,
        LocalDateTime createdAt
) {
}