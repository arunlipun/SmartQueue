
package com.kitchen.queue.config;

import com.kitchen.queue.entity.KitchenConfiguration;
import com.kitchen.queue.repository.KitchenConfigurationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class KitchenConfigurationInitializer implements CommandLineRunner {

    private final KitchenConfigurationRepository repository;

    @Value("${kitchen.queue.default-max-concurrent-orders:6}")
    private int defaultCapacity;

    @Override
    public void run(String... args) {

        if (!repository.existsById(KitchenConfiguration.CONFIG_ID)) {

            KitchenConfiguration config = KitchenConfiguration.builder()
                    .id(KitchenConfiguration.CONFIG_ID)
                    .maxConcurrentOrders(defaultCapacity)
                    .build();

            repository.save(config);
        }
    }
}
