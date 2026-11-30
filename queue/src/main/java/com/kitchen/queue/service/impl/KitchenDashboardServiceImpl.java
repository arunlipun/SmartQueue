
package com.kitchen.queue.service.impl;

import com.kitchen.queue.dto.response.KitchenCapacityResponse;
import com.kitchen.queue.dto.response.KitchenDashboardResponse;
import com.kitchen.queue.entity.KitchenQueueEntry;
import com.kitchen.queue.enums.QueueStatus;
import com.kitchen.queue.repository.KitchenQueueRepository;
import com.kitchen.queue.service.KitchenCapacityService;
import com.kitchen.queue.service.KitchenDashboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class KitchenDashboardServiceImpl
        implements KitchenDashboardService {

    private final KitchenQueueRepository queueRepository;
    private final KitchenCapacityService capacityService;

    @Override
    @Transactional(readOnly = true)
    public KitchenDashboardResponse getDashboard() {

        long waiting = queueRepository.countByStatus(QueueStatus.WAITING);
        long assigned = queueRepository.countByStatus(QueueStatus.ASSIGNED);
        long preparing = queueRepository.countByStatus(QueueStatus.PREPARING);
        long ready = queueRepository.countByStatus(QueueStatus.READY);
        long cancelled = queueRepository.countByStatus(QueueStatus.CANCELLED);
        long failed = queueRepository.countByStatus(QueueStatus.FAILED);

        KitchenCapacityResponse capacity = capacityService.getCapacity();

        List<KitchenQueueEntry> readyOrders =
                queueRepository.findByStatusOrderByQueuedAtAscIdAsc(
                        QueueStatus.READY
                );

        double averagePreparationMinutes = readyOrders.stream()
                .filter(order -> order.getStartedAt() != null
                        && order.getCompletedAt() != null)
                .mapToLong(order -> Duration.between(
                        order.getStartedAt(),
                        order.getCompletedAt()
                ).toMinutes())
                .average()
                .orElse(0.0);

        return new KitchenDashboardResponse(
                waiting,
                assigned,
                preparing,
                ready,
                cancelled,
                failed,
                capacity.maxConcurrentOrders(),
                capacity.availableSlots(),
                averagePreparationMinutes
        );
    }
}
