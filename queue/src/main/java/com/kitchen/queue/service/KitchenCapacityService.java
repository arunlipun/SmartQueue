
package com.kitchen.queue.service;

import com.kitchen.queue.dto.request.KitchenCapacityRequest;
import com.kitchen.queue.dto.response.KitchenCapacityResponse;

public interface KitchenCapacityService {

    // FR-02: Get current kitchen capacity
    KitchenCapacityResponse getCapacity();

    // FR-02: Manager updates kitchen capacity
    KitchenCapacityResponse updateCapacity(
            KitchenCapacityRequest request
    );

    // Check if kitchen has an available slot
    boolean hasAvailableCapacity();

}
