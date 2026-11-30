
package com.kitchen.queue.dto.response;

import com.kitchen.queue.enums.QueueStatus;
import java.time.LocalDateTime;

public record QueueEntryResponse(

        Long id,
        Long orderId,
        QueueStatus status,
        LocalDateTime queuedAt,
        LocalDateTime assignedAt,
        LocalDateTime startedAt,
        LocalDateTime completedAt,
        Long chefId

) {
}
