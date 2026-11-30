
package com.kitchen.queue.dto.response;

import com.kitchen.queue.enums.QueueStatus;
import java.time.LocalDateTime;

public record QueuePositionResponse(

        Long orderId,
        QueueStatus status,
        int queuePosition,
        Long estimatedWaitMinutes,
        LocalDateTime estimatedReadyAt

) {
}
