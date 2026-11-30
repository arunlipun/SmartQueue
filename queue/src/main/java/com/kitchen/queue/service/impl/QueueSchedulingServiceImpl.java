
package com.kitchen.queue.service.impl;

import com.kitchen.queue.entity.KitchenConfiguration;
import com.kitchen.queue.entity.KitchenQueueEntry;
import com.kitchen.queue.enums.QueueStatus;
import com.kitchen.queue.repository.KitchenConfigurationRepository;
import com.kitchen.queue.repository.KitchenQueueRepository;
import com.kitchen.queue.service.QueueSchedulingService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class QueueSchedulingServiceImpl
        implements QueueSchedulingService {

    private final KitchenConfigurationRepository configRepository;
    private final KitchenQueueRepository queueRepository;

    @Override
    @Transactional
    public void allocateWaitingOrders() {

        KitchenConfiguration config = configRepository
                .findByIdForUpdate(KitchenConfiguration.CONFIG_ID)
                .orElseThrow(() -> new IllegalStateException(
                        "Kitchen configuration not initialized"
                ));

        long activeOrders =
                queueRepository.countByStatus(QueueStatus.ASSIGNED)
                        + queueRepository.countByStatus(QueueStatus.PREPARING);

        long availableSlots =
                config.getMaxConcurrentOrders() - activeOrders;

        if (availableSlots <= 0) {
            return;
        }

        List<KitchenQueueEntry> waitingOrders =
                queueRepository.findByStatusOrderByQueuedAtAscIdAsc(
                        QueueStatus.WAITING
                );

        waitingOrders.stream()
                .limit(availableSlots)
                .forEach(order -> {
                    order.setStatus(QueueStatus.ASSIGNED);
                    order.setAssignedAt(LocalDateTime.now());
                });

    }
}
