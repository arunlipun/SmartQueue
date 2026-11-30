package com.orderservice.dto.response;

import java.math.BigDecimal;

public record MenuItemResponse(
        Long id,
        String name,
        BigDecimal price,
        Integer availableQuantity,
        Boolean active
) {}