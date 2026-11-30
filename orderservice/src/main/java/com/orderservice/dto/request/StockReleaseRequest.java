package com.orderservice.dto.request;

public record StockReleaseRequest(
        String orderId,
        Long menuItemId
) {}