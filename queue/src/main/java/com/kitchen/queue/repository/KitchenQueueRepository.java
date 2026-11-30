package com.kitchen.queue.repository;




import com.kitchen.queue.entity.KitchenQueueEntry;
import com.kitchen.queue.enums.QueueStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface KitchenQueueRepository
        extends JpaRepository<KitchenQueueEntry, Long> {

    // Find queue entry by Order ID
    Optional<KitchenQueueEntry> findByOrderId(Long orderId);

    // Check whether an order already exists
    boolean existsByOrderId(Long orderId);

    // Get queue entries by status in FIFO order
    List<KitchenQueueEntry> findByStatusOrderByQueuedAtAscIdAsc(
            QueueStatus status
    );

    // Count orders with a particular status
    long countByStatus(QueueStatus status);
}
