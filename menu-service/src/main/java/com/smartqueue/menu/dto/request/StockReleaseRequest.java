package com.smartqueue.menu.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record StockReleaseRequest(

        @NotBlank
        String orderId,

        @NotNull
        @Positive
        Long menuItemId
) {
}