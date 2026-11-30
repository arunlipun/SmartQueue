
package com.kitchen.queue.dto.request;

import jakarta.validation.constraints.NotNull;

public record QueueEntryRequest(

        @NotNull(message = "Order ID is required")
        Long orderId

) {
}
