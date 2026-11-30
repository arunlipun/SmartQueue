
package com.kitchen.queue.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "kitchen_configuration")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class KitchenConfiguration {

    public static final Long CONFIG_ID = 1L;

    @Id
    private Long id;

    @Column(nullable = false)
    private Integer maxConcurrentOrders;
}
