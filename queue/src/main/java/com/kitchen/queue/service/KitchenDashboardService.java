
package com.kitchen.queue.service;

import com.kitchen.queue.dto.response.KitchenDashboardResponse;

public interface KitchenDashboardService {

    // FR-07: Get complete kitchen dashboard statistics
    KitchenDashboardResponse getDashboard();

}
