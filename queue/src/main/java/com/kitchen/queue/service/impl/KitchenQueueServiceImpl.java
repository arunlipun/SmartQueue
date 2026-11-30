
package com.kitchen.queue.service.impl;

import com.kitchen.queue.client.OrderClient;
import com.kitchen.queue.client.OrderResponse;
import com.kitchen.queue.dto.request.QueueEntryRequest;
import com.kitchen.queue.dto.response.KitchenCapacityResponse;
import com.kitchen.queue.dto.response.QueueEntryResponse;
import com.kitchen.queue.dto.response.QueuePositionResponse;
import com.kitchen.queue.entity.KitchenQueueEntry;
import com.kitchen.queue.enums.QueueStatus;
import com.kitchen.queue.repository.KitchenQueueRepository;
import com.kitchen.queue.service.KitchenCapacityService;
import com.kitchen.queue.service.KitchenQueueService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class KitchenQueueServiceImpl implements KitchenQueueService {

    private final KitchenQueueRepository repository;
    private final OrderClient orderClient;
    private final KitchenCapacityService capacityService;

    // FR-01: Add only CONFIRMED orders to kitchen queue
    @Override
    @Transactional
    public QueueEntryResponse addToQueue(QueueEntryRequest request) {

        Long orderId = request.orderId();

        // Step 1: Check if order already exists in kitchen queue
        Optional<KitchenQueueEntry> existing =
                repository.findByOrderId(orderId);

        if (existing.isPresent()) {
            return toResponse(existing.get());
        }

        // Step 2: Fetch order details from Order Service
        OrderResponse order = orderClient.getOrderById(orderId);

//        System.out.println("========== FEIGN DEBUG ==========");
//        System.out.println("Requested Order ID: " + orderId);
//        System.out.println("Feign Response: " + order);
//        if (order != null) {
//            System.out.println("Received Order ID: " + order.id());
//            System.out.println("Received Status: [" + order.status() + "]");
//        }
//        System.out.println("=================================");

        // Step 3: Validate order status
        if (order == null
                || !orderId.equals(order.id())
                || !"CONFIRMED".equals(order.status())) {

            throw new IllegalStateException(
                    "Only CONFIRMED orders can enter kitchen queue"
            );
        }

        // Step 4: Create new WAITING queue entry
        KitchenQueueEntry entry = KitchenQueueEntry.builder()
                .orderId(orderId)
                .status(QueueStatus.WAITING)
                .build();

        return toResponse(repository.save(entry));
    }

    // Get queue entry by order ID
    @Override
    @Transactional(readOnly = true)
    public QueueEntryResponse getByOrderId(Long orderId) {

        KitchenQueueEntry entry = repository.findByOrderId(orderId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Queue entry not found for order: " + orderId
                ));

        return toResponse(entry);
    }

    // Get all kitchen queue entries
    @Override
    @Transactional(readOnly = true)
    public List<QueueEntryResponse> getAllQueueEntries() {

        return repository.findAll()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    // FR-03: Get WAITING orders in FIFO order
    @Override
    @Transactional(readOnly = true)
    public List<QueueEntryResponse> getWaitingQueue() {

        return repository.findByStatusOrderByQueuedAtAscIdAsc(
                        QueueStatus.WAITING
                )
                .stream()
                .map(this::toResponse)
                .toList();
    }

    // FR-04: Status transitions (next implementation)

    @Override
    @Transactional
    public QueueEntryResponse updateStatus(
            Long orderId, QueueStatus newStatus) {

        KitchenQueueEntry entry = repository.findByOrderId(orderId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Queue entry not found for order: " + orderId
                ));

        QueueStatus currentStatus = entry.getStatus();

        // Repeated request: return current state
        if (currentStatus == newStatus) {
            return toResponse(entry);
        }

        // Validate allowed status transitions
        boolean validTransition = switch (currentStatus) {

            case ASSIGNED ->
                    newStatus == QueueStatus.PREPARING
                            || newStatus == QueueStatus.FAILED;

            case PREPARING ->
                    newStatus == QueueStatus.READY
                            || newStatus == QueueStatus.FAILED;

            default -> false;
        };

        if (!validTransition) {
            throw new IllegalStateException(
                    "Invalid kitchen status transition: "
                            + currentStatus + " -> " + newStatus
            );
        }

        LocalDateTime now = LocalDateTime.now();

        // Update timestamps
        if (newStatus == QueueStatus.PREPARING) {
            entry.setStartedAt(now);
        }

        if (newStatus == QueueStatus.READY) {
            entry.setCompletedAt(now);
        }

        entry.setStatus(newStatus);

        return toResponse(repository.save(entry));
    }


    // FR-05: Queue position and estimated wait time

    @Override
    @Transactional(readOnly = true)
    public QueuePositionResponse getQueuePosition(Long orderId) {

        KitchenQueueEntry entry = repository.findByOrderId(orderId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Queue entry not found for order: " + orderId
                ));

        if (entry.getStatus() != QueueStatus.WAITING) {
            throw new IllegalStateException(
                    "Queue position is available only for WAITING orders"
            );
        }

        List<KitchenQueueEntry> waitingOrders =
                repository.findByStatusOrderByQueuedAtAscIdAsc(
                        QueueStatus.WAITING
                );

        int position = 0;

        for (int i = 0; i < waitingOrders.size(); i++) {
            if (waitingOrders.get(i).getOrderId().equals(orderId)) {
                position = i + 1;
                break;
            }
        }

        if (position == 0) {
            throw new IllegalStateException(
                    "Order not found in waiting queue"
            );
        }

        KitchenCapacityResponse capacity =
                capacityService.getCapacity();

        int maxCapacity = capacity.maxConcurrentOrders();

        long availableSlots = capacity.availableSlots();

        long averagePreparationMinutes = 15;

        long ordersAhead = position - 1L;

        long estimatedWaitMinutes;

        if (ordersAhead < availableSlots) {
            estimatedWaitMinutes = 0;
        } else {
            long remainingOrders =
                    ordersAhead - availableSlots;

            long batchesAhead =
                    (remainingOrders / maxCapacity) + 1;

            estimatedWaitMinutes =
                    batchesAhead * averagePreparationMinutes;
        }

        LocalDateTime estimatedReadyAt =
                LocalDateTime.now().plusMinutes(
                        estimatedWaitMinutes + averagePreparationMinutes
                );

        return new QueuePositionResponse(
                orderId,
                entry.getStatus(),
                position,
                estimatedWaitMinutes,
                estimatedReadyAt
        );
    }


    // FR-06: Cancel kitchen queue entry

    @Override
    @Transactional
    public QueueEntryResponse cancelQueueEntry(Long orderId) {

        KitchenQueueEntry entry = repository.findByOrderId(orderId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Queue entry not found for order: " + orderId
                ));

        QueueStatus currentStatus = entry.getStatus();

        // Idempotent cancellation
        if (currentStatus == QueueStatus.CANCELLED) {
            return toResponse(entry);
        }

        // Only waiting orders can be cancelled locally
        if (currentStatus != QueueStatus.WAITING) {
            throw new IllegalStateException(
                    "Cannot cancel kitchen order in status: " + currentStatus
            );
        }

        entry.setStatus(QueueStatus.CANCELLED);

        return toResponse(repository.save(entry));
    }


    // Convert entity to response DTO
    private QueueEntryResponse toResponse(KitchenQueueEntry entry) {

        return new QueueEntryResponse(
                entry.getId(),
                entry.getOrderId(),
                entry.getStatus(),
                entry.getQueuedAt(),
                entry.getAssignedAt(),
                entry.getStartedAt(),
                entry.getCompletedAt(),
                entry.getChefId()
        );
    }
}
