
package com.kitchen.queue.dto.response;

public record KitchenCapacityResponse(

        int maxConcurrentOrders,
        long activeOrders,
        long availableSlots

) {
}
