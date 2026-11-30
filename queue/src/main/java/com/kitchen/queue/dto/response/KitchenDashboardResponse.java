
package com.kitchen.queue.dto.response;

public record KitchenDashboardResponse(

//        long waitingOrders,
//        long assignedOrders,
//        long preparingOrders,
//        long readyOrders,
//        long completedOrders,
//        long cancelledOrders,
//        long failedOrders,
//        int maxConcurrentOrders,
//        long availableSlots,
//        double averagePreparationMinutes,
//        long delayedOrders

        long waitingOrders,
        long assignedOrders,
        long preparingOrders,
        long readyOrders,
        long cancelledOrders,
        long failedOrders,
        int maxConcurrentOrders,
        long availableSlots,
        double averagePreparationMinutes

) {
}
