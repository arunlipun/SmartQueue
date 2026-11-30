
package com.smartqueue.menu.repository;

import com.smartqueue.menu.entity.MenuItem;
import com.smartqueue.menu.enums.MenuCategory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MenuItemRepository extends JpaRepository<MenuItem, Long> {

    boolean existsByNameIgnoreCase(String name);

    List<MenuItem> findByActiveTrue();

    List<MenuItem> findByCategoryAndActiveTrue(MenuCategory category);

    List<MenuItem> findByNameContainingIgnoreCaseAndActiveTrue(String keyword);
}
