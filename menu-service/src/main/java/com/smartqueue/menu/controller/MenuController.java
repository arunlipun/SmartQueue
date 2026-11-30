
package com.smartqueue.menu.controller;

import com.smartqueue.menu.dto.request.CreateMenuItemRequest;
import com.smartqueue.menu.dto.request.UpdateMenuItemRequest;
import com.smartqueue.menu.dto.response.MenuItemResponse;
import com.smartqueue.menu.enums.MenuCategory;
import com.smartqueue.menu.service.MenuService;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/v1/menu")
@RequiredArgsConstructor
@Validated
public class MenuController {

    private final MenuService menuService;

    // 1. CREATE MENU ITEM
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<MenuItemResponse> createMenuItem(

            @Valid @RequestBody CreateMenuItemRequest request) {
        System.out.println("Authorities: " + SecurityContextHolder.getContext().getAuthentication().getAuthorities());
        System.out.println("Auth: " + SecurityContextHolder.getContext().getAuthentication());

        MenuItemResponse response =
                menuService.createMenuItem(request);

        URI location = URI.create(
                "/api/v1/menu/" + response.id()
        );

        return ResponseEntity
                .created(location)
                .body(response);
    }

    // 2. GET ALL MENU ITEMS
    @GetMapping
    public ResponseEntity<List<MenuItemResponse>> getAllMenuItems() {

        return ResponseEntity.ok(
                menuService.getAllMenuItems()
        );
    }

    // 3. GET ACTIVE MENU ITEMS
    @GetMapping("/available")
    public ResponseEntity<List<MenuItemResponse>> getAvailableMenuItems() {

        return ResponseEntity.ok(
                menuService.getAvailableMenuItems()
        );
    }

    // 4. GET MENU ITEMS BY CATEGORY
    @GetMapping("/category/{category}")
    public ResponseEntity<List<MenuItemResponse>> getByCategory(
            @PathVariable MenuCategory category) {

        return ResponseEntity.ok(
                menuService.getMenuItemsByCategory(category)
        );
    }

    // 5. SEARCH MENU ITEMS
    @GetMapping("/search")
    public ResponseEntity<List<MenuItemResponse>> searchMenuItems(
            @RequestParam String keyword) {

        return ResponseEntity.ok(
                menuService.searchMenuItems(keyword)
        );
    }

    // 6. GET MENU ITEM BY ID
    @GetMapping("/{id}")
    public ResponseEntity<MenuItemResponse> getMenuItemById(
            @PathVariable @Positive Long id) {

        return ResponseEntity.ok(
                menuService.getMenuItemById(id)
        );
    }

    // 7. UPDATE MENU ITEM
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<MenuItemResponse> updateMenuItem(
            @PathVariable @Positive Long id,
            @Valid @RequestBody UpdateMenuItemRequest request) {

        return ResponseEntity.ok(
                menuService.updateMenuItem(id, request)
        );
    }

    // 8. SOFT DELETE MENU ITEM
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteMenuItem(
            @PathVariable @Positive Long id) {

        menuService.deleteMenuItem(id);

        return ResponseEntity.noContent().build();
    }
}
