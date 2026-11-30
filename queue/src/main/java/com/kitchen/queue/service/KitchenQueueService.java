
package com.kitchen.queue.service;

import com.kitchen.queue.dto.request.QueueEntryRequest;
import com.kitchen.queue.dto.response.QueueEntryResponse;
import com.kitchen.queue.dto.response.QueuePositionResponse;
import com.kitchen.queue.enums.QueueStatus;

import java.util.List;

public interface KitchenQueueService {

    // FR-01: Add confirmed order to kitchen queue
    QueueEntryResponse addToQueue(QueueEntryRequest request);

    // Get queue entry by order ID
    QueueEntryResponse getByOrderId(Long orderId);

    // Get all queue entries
    List<QueueEntryResponse> getAllQueueEntries();

    // FR-03: Get waiting orders in FIFO order
    List<QueueEntryResponse> getWaitingQueue();

    // FR-04: Update kitchen preparation status
    QueueEntryResponse updateStatus(Long orderId, QueueStatus status);

    // FR-05: Get queue position and estimated ready time
    QueuePositionResponse getQueuePosition(Long orderId);

    // FR-06: Cancel kitchen queue entry
    QueueEntryResponse cancelQueueEntry(Long orderId);

}
