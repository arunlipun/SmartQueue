
package com.smartqueue.menu.mapper;

import com.smartqueue.menu.dto.request.CreateMenuItemRequest;
import com.smartqueue.menu.dto.request.UpdateMenuItemRequest;
import com.smartqueue.menu.dto.response.MenuItemResponse;
import com.smartqueue.menu.entity.MenuItem;

import java.time.LocalDateTime;

import org.springframework.stereotype.Component;

@Component
public class MenuItemMapper {

    // Convert Create Request DTO to Entity
    public MenuItem toEntity(CreateMenuItemRequest request) {

        LocalDateTime now = LocalDateTime.now();
        return MenuItem.builder()
                .name(request.name())
                .description(request.description())
                .price(request.price())
                .category(request.category())
                .availableQuantity(request.availableQuantity())
                .active(true)
                .createdAt(now)
                .updatedAt(now)
                .build();
    }

    // Convert Entity to Response DTO
    public MenuItemResponse toResponse(MenuItem entity) {

        return new MenuItemResponse(
                entity.getId(),
                entity.getName(),
                entity.getDescription(),
                entity.getPrice(),
                entity.getCategory(),
                entity.getAvailableQuantity(),
                entity.getActive(),
                entity.getCreatedAt(),
                entity.getUpdatedAt()
        );
    }

    // Update existing Entity from Request DTO
    public void updateEntity(
            UpdateMenuItemRequest request,
            MenuItem entity) {

        entity.setName(request.name());
        entity.setDescription(request.description());
        entity.setPrice(request.price());
        entity.setCategory(request.category());
        entity.setActive(request.active());
    }
}
