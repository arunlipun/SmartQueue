
package com.kitchen.queue.service.impl;

import com.kitchen.queue.dto.request.KitchenCapacityRequest;
import com.kitchen.queue.dto.response.KitchenCapacityResponse;
import com.kitchen.queue.entity.KitchenConfiguration;
import com.kitchen.queue.enums.QueueStatus;
import com.kitchen.queue.repository.KitchenConfigurationRepository;
import com.kitchen.queue.repository.KitchenQueueRepository;
import com.kitchen.queue.service.KitchenCapacityService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class KitchenCapacityServiceImpl
        implements KitchenCapacityService {

    private final KitchenConfigurationRepository configRepository;
    private final KitchenQueueRepository queueRepository;

    @Value("${kitchen.queue.default-max-concurrent-orders:6}")
    private int defaultCapacity;

    @Override
    @Transactional(readOnly = true)
    public KitchenCapacityResponse getCapacity() {

        int maxCapacity = configRepository
                .findById(KitchenConfiguration.CONFIG_ID)
                .map(KitchenConfiguration::getMaxConcurrentOrders)
                .orElse(defaultCapacity);

        long activeOrders = countActiveOrders();

        return new KitchenCapacityResponse(
                maxCapacity,
                activeOrders,
                Math.max(0L, maxCapacity - activeOrders)
        );
    }



    @Override
    @Transactional
    public KitchenCapacityResponse updateCapacity(
            KitchenCapacityRequest request) {

        // Lock the fixed kitchen configuration row
        KitchenConfiguration lockedConfig = configRepository
                .findByIdForUpdate(KitchenConfiguration.CONFIG_ID)
                .orElseThrow(() -> new IllegalStateException(
                        "Kitchen configuration not initialized"
                ));

        // Update kitchen capacity
        lockedConfig.setMaxConcurrentOrders(
                request.maxConcurrentOrders()
        );

        configRepository.save(lockedConfig);

        // Calculate active orders
        long activeOrders = countActiveOrders();

        int maxCapacity = lockedConfig.getMaxConcurrentOrders();

        return new KitchenCapacityResponse(
                maxCapacity,
                activeOrders,
                Math.max(0L, maxCapacity - activeOrders)
        );
    }


    @Override
    @Transactional(readOnly = true)
    public boolean hasAvailableCapacity() {

        return getCapacity().availableSlots() > 0;
    }

    private long countActiveOrders() {

        return queueRepository.countByStatus(QueueStatus.ASSIGNED)
                + queueRepository.countByStatus(QueueStatus.PREPARING);
    }
}
