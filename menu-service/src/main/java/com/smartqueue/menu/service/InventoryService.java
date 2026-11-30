
package com.smartqueue.menu.service;

import com.smartqueue.menu.dto.request.StockReservationRequest;
import com.smartqueue.menu.dto.request.StockReleaseRequest;
import com.smartqueue.menu.dto.response.StockReservationResponse;

import java.util.List;

public interface InventoryService {

    StockReservationResponse reserveStock(
            StockReservationRequest request
    );

    StockReservationResponse confirmReservation(
            String orderId,
            Long menuItemId
    );

    StockReservationResponse releaseStock(
            StockReleaseRequest request
    );

    List<StockReservationResponse> getReservationsByOrderId(
            String orderId
    );

    void addStock(Long menuItemId, Integer quantity);

    StockReservationResponse updateReservedQuantity(
            String orderId,
            Long menuItemId,
            Integer newQuantity
    );
}
