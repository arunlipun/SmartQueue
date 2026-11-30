
package com.kitchen.queue.controller;

import com.kitchen.queue.dto.request.KitchenCapacityRequest;
import com.kitchen.queue.dto.response.KitchenCapacityResponse;
import com.kitchen.queue.service.KitchenCapacityService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/kitchen/capacity")
@RequiredArgsConstructor
public class KitchenCapacityController {

    private final KitchenCapacityService capacityService;

    // FR-02: Get current kitchen capacity
    @GetMapping
    @PreAuthorize("hasAnyRole('KITCHEN', 'ADMIN','USER')")
    public ResponseEntity<KitchenCapacityResponse> getCapacity() {

        return ResponseEntity.ok(
                capacityService.getCapacity()
        );
    }

    // FR-02: Update kitchen capacity
    @PutMapping
    @PreAuthorize("hasAnyRole('KITCHEN', 'ADMIN')")
    public ResponseEntity<KitchenCapacityResponse> updateCapacity(
            @Valid @RequestBody KitchenCapacityRequest request) {

        return ResponseEntity.ok(
                capacityService.updateCapacity(request)
        );
    }
}
