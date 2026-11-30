
package com.kitchen.queue.controller;

import com.kitchen.queue.dto.response.KitchenDashboardResponse;
import com.kitchen.queue.service.KitchenDashboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/kitchen/dashboard")
@RequiredArgsConstructor
public class KitchenDashboardController {

    private final KitchenDashboardService dashboardService;

    @GetMapping
    @PreAuthorize("hasAnyRole('KITCHEN', 'ADMIN')")
    public ResponseEntity<KitchenDashboardResponse> getDashboard() {

        return ResponseEntity.ok(
                dashboardService.getDashboard()
        );
    }
}
