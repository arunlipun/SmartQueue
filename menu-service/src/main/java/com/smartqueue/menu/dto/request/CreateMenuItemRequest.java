package com.smartqueue.menu.dto.request;

import com.smartqueue.menu.enums.MenuCategory;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;

public record CreateMenuItemRequest(

        @NotBlank(message = "Item name is required")
        @Size(max = 120)
        String name,

        @Size(max = 500)
        String description,

        @NotNull(message = "Price is required")
        @DecimalMin(value = "0.01")
        @Digits(integer = 8, fraction = 2)
        BigDecimal price,

        @NotNull(message = "Category is required")
        MenuCategory category,

        @NotNull(message = "Quantity is required")
        @Min(value = 0)
        Integer availableQuantity
) {
}