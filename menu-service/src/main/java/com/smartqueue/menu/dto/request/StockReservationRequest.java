package com.smartqueue.menu.dto.request;

import jakarta.validation.constraints.*;

public record StockReservationRequest(

        @NotBlank(message = "Order ID is required")
        String orderId,

        @NotNull(message = "Menu item ID is required")
        @Positive
        Long menuItemId,

        @NotNull(message = "Quantity is required")
        @Positive
        Integer quantity
) {
}