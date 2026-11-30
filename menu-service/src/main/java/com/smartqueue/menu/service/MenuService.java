
package com.smartqueue.menu.service;

import com.smartqueue.menu.dto.request.CreateMenuItemRequest;
import com.smartqueue.menu.dto.request.UpdateMenuItemRequest;
import com.smartqueue.menu.dto.response.MenuItemResponse;
import com.smartqueue.menu.enums.MenuCategory;

import java.util.List;

public interface MenuService {

    MenuItemResponse createMenuItem(CreateMenuItemRequest request);

    MenuItemResponse getMenuItemById(Long id);

    List<MenuItemResponse> getAllMenuItems();

    List<MenuItemResponse> getAvailableMenuItems();

    List<MenuItemResponse> getMenuItemsByCategory(MenuCategory category);

    List<MenuItemResponse> searchMenuItems(String keyword);

    MenuItemResponse updateMenuItem(Long id, UpdateMenuItemRequest request);

    void deleteMenuItem(Long id);
}
