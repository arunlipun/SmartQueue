
package com.kitchen.queue.entity;

import com.kitchen.queue.enums.QueueStatus;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(
        name = "kitchen_queue",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_kitchen_order_id",
                        columnNames = "order_id"
                )
        }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class KitchenQueueEntry {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "order_id", nullable = false)
    private Long orderId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private QueueStatus status;

    @Column(nullable = false, updatable = false)
    private LocalDateTime queuedAt;

    private LocalDateTime assignedAt;

    private LocalDateTime startedAt;

    private LocalDateTime completedAt;

    private Long chefId;

    @PrePersist
    public void onCreate() {
        if (queuedAt == null) {
            queuedAt = LocalDateTime.now();
        }

        if (status == null) {
            status = QueueStatus.WAITING;
        }
    }
}
