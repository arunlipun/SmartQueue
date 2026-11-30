package com.smartqueue.menu.dto.response;

import com.smartqueue.menu.enums.MenuCategory;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record MenuItemResponse(

        Long id,
        String name,
        String description,
        BigDecimal price,
        MenuCategory category,
        Integer availableQuantity,
        Boolean active,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}