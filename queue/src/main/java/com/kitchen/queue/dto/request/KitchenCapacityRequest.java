
package com.kitchen.queue.dto.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record KitchenCapacityRequest(

        @NotNull(message = "Kitchen capacity is required")
        @Min(value = 1, message = "Capacity must be at least 1")
        Integer maxConcurrentOrders

) {
}
