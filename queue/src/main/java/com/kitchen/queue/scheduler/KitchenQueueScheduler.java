
package com.kitchen.queue.scheduler;

import com.kitchen.queue.service.QueueSchedulingService;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class KitchenQueueScheduler {

    private final QueueSchedulingService schedulingService;

    @Scheduled(
            fixedDelayString = "${kitchen.queue.scheduler-delay-ms}"
    )
    public void processQueue() {

        schedulingService.allocateWaitingOrders();
    }
}
