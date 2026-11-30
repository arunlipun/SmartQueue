package com.smartqueue.menu.dto.request;

import com.smartqueue.menu.enums.MenuCategory;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;

public record UpdateMenuItemRequest(

        @NotBlank
        @Size(max = 120)
        String name,

        @Size(max = 500)
        String description,

        @NotNull
        @DecimalMin("0.01")
        @Digits(integer = 8, fraction = 2)
        BigDecimal price,

        @NotNull
        MenuCategory category,

        @NotNull
        Boolean active
) {
}