
package com.orderservice.dto.request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record OrderItemRequest(

        @NotNull
        @Positive
        Long menuItemId,

        @NotNull
        @Positive
        Integer quantity

) {}
