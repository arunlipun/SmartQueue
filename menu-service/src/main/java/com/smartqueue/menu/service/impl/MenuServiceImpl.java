
package com.smartqueue.menu.service.impl;

import com.smartqueue.menu.dto.request.CreateMenuItemRequest;
import com.smartqueue.menu.dto.request.UpdateMenuItemRequest;
import com.smartqueue.menu.dto.response.MenuItemResponse;
import com.smartqueue.menu.entity.MenuItem;
import com.smartqueue.menu.enums.MenuCategory;
import com.smartqueue.menu.exception.DuplicateMenuItemException;
import com.smartqueue.menu.exception.ResourceNotFoundException;
import com.smartqueue.menu.mapper.MenuItemMapper;
import com.smartqueue.menu.repository.MenuItemRepository;
import com.smartqueue.menu.service.MenuService;

import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class MenuServiceImpl implements MenuService {

    private final MenuItemRepository menuItemRepository;
    private final MenuItemMapper menuItemMapper;

    // 1. CREATE MENU ITEM
    @Override
    @Transactional
    @CacheEvict(value = "menuItems", allEntries = true)
    public MenuItemResponse createMenuItem(
            CreateMenuItemRequest request) {

        if (menuItemRepository.existsByNameIgnoreCase(request.name())) {
            throw new DuplicateMenuItemException(
                    "Menu item already exists: " + request.name()
            );
        }

        MenuItem menuItem = menuItemMapper.toEntity(request);

        MenuItem savedItem = menuItemRepository.save(menuItem);

        return menuItemMapper.toResponse(savedItem);
    }

    // 2. GET MENU ITEM BY ID
    @Override
    @Cacheable(value = "menuItems", key = "#id")
    public MenuItemResponse getMenuItemById(Long id) {

        MenuItem menuItem = findMenuItem(id);

        return menuItemMapper.toResponse(menuItem);
    }

    // 3. GET ALL MENU ITEMS
    @Override
    @Cacheable(value = "menuItems", key = "'all'")
    public List<MenuItemResponse> getAllMenuItems() {

        return menuItemRepository.findAll()
                .stream()
                .map(menuItemMapper::toResponse)
                .toList();
    }

    // 4. GET ACTIVE MENU ITEMS
    @Override
    public List<MenuItemResponse> getAvailableMenuItems() {

        return menuItemRepository.findByActiveTrue()
                .stream()
                .map(menuItemMapper::toResponse)
                .toList();
    }

    // 5. FILTER BY CATEGORY
    @Override
    public List<MenuItemResponse> getMenuItemsByCategory(
            MenuCategory category) {

        return menuItemRepository
                .findByCategoryAndActiveTrue(category)
                .stream()
                .map(menuItemMapper::toResponse)
                .toList();
    }

    // 6. SEARCH MENU ITEMS
    @Override
    public List<MenuItemResponse> searchMenuItems(String keyword) {

        if (keyword == null || keyword.isBlank()) {
            return getAvailableMenuItems();
        }

        return menuItemRepository
                .findByNameContainingIgnoreCaseAndActiveTrue(
                        keyword.trim()
                )
                .stream()
                .map(menuItemMapper::toResponse)
                .toList();
    }

    // 7. UPDATE MENU ITEM
    @Override
    @Transactional
    @CacheEvict(value = "menuItems", allEntries = true)
    public MenuItemResponse updateMenuItem(
            Long id,
            UpdateMenuItemRequest request) {

        MenuItem menuItem = findMenuItem(id);

        // Prevent another item from using the same name
        if (!menuItem.getName().equalsIgnoreCase(request.name())
                && menuItemRepository.existsByNameIgnoreCase(request.name())) {

            throw new DuplicateMenuItemException(
                    "Menu item already exists: " + request.name()
            );
        }

        menuItemMapper.updateEntity(request, menuItem);

        MenuItem updatedItem = menuItemRepository.save(menuItem);

        return menuItemMapper.toResponse(updatedItem);
    }

    // 8. SOFT DELETE MENU ITEM
    @Override
    @Transactional
    @CacheEvict(value = "menuItems", allEntries = true)
    public void deleteMenuItem(Long id) {

        MenuItem menuItem = findMenuItem(id);

        menuItem.setActive(false);

        menuItemRepository.save(menuItem);
    }

    // REUSABLE PRIVATE METHOD
    private MenuItem findMenuItem(Long id) {

        return menuItemRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Menu item not found with ID: " + id
                        )
                );
    }
}
