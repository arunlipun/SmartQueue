
package com.kitchen.queue.controller;

import com.kitchen.queue.dto.request.QueueEntryRequest;
import com.kitchen.queue.dto.response.QueueEntryResponse;
import com.kitchen.queue.dto.response.QueuePositionResponse;
import com.kitchen.queue.enums.QueueStatus;
import com.kitchen.queue.service.KitchenQueueService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/kitchen/queue")
@RequiredArgsConstructor
public class KitchenQueueController {

    private final KitchenQueueService kitchenQueueService;

    // FR-01: Add order to kitchen queue
    @PostMapping
    @PreAuthorize("hasAnyRole('KITCHEN', 'ADMIN')")
    public ResponseEntity<QueueEntryResponse> addToQueue(
            @Valid @RequestBody QueueEntryRequest request) {

        QueueEntryResponse response =
                kitchenQueueService.addToQueue(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    // Get queue entry by order ID
    @GetMapping("/order/{orderId}")
    @PreAuthorize("hasAnyRole('KITCHEN', 'ADMIN','USER')")
    public ResponseEntity<QueueEntryResponse> getByOrderId(
            @PathVariable Long orderId) {

        return ResponseEntity.ok(
                kitchenQueueService.getByOrderId(orderId)
        );
    }

    // Get all queue entries
    @GetMapping
    @PreAuthorize("hasAnyRole('KITCHEN', 'ADMIN')")
    public ResponseEntity<List<QueueEntryResponse>> getAllQueueEntries() {

        return ResponseEntity.ok(
                kitchenQueueService.getAllQueueEntries()
        );
    }

    // FR-03: Get waiting orders in FIFO order
    @GetMapping("/waiting")
    @PreAuthorize("hasAnyRole('KITCHEN', 'ADMIN')")
    public ResponseEntity<List<QueueEntryResponse>> getWaitingQueue() {

        return ResponseEntity.ok(
                kitchenQueueService.getWaitingQueue()
        );
    }



    @PatchMapping("/order/{orderId}/status")
    @PreAuthorize("hasAnyRole('KITCHEN', 'ADMIN')")
    public ResponseEntity<QueueEntryResponse> updateStatus(
            @PathVariable Long orderId,
            @RequestParam QueueStatus status) {

        return ResponseEntity.ok(
                kitchenQueueService.updateStatus(orderId, status)
        );
    }


    @GetMapping("/order/{orderId}/position")
    @PreAuthorize("hasAnyRole('KITCHEN', 'ADMIN','USER')")
    public ResponseEntity<QueuePositionResponse> getQueuePosition(
            @PathVariable Long orderId) {

        return ResponseEntity.ok(
                kitchenQueueService.getQueuePosition(orderId)
        );
    }


    @PatchMapping("/order/{orderId}/cancel")
    @PreAuthorize("hasAnyRole('KITCHEN', 'ADMIN','USER')")
    public ResponseEntity<QueueEntryResponse> cancelQueueEntry(
            @PathVariable Long orderId) {

        return ResponseEntity.ok(
                kitchenQueueService.cancelQueueEntry(orderId)
        );
    }



}
