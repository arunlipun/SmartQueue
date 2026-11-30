
package com.smartqueue.menu.service.impl;

import com.smartqueue.menu.dto.request.StockReleaseRequest;
import com.smartqueue.menu.dto.request.StockReservationRequest;
import com.smartqueue.menu.dto.response.StockReservationResponse;
import com.smartqueue.menu.entity.MenuItem;
import com.smartqueue.menu.entity.StockReservation;
import com.smartqueue.menu.enums.ReservationStatus;
import com.smartqueue.menu.exception.InsufficientStockException;
import com.smartqueue.menu.exception.InvalidReservationException;
import com.smartqueue.menu.exception.ResourceNotFoundException;
import com.smartqueue.menu.repository.MenuItemRepository;
import com.smartqueue.menu.repository.StockReservationRepository;
import com.smartqueue.menu.service.InventoryService;

import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class InventoryServiceImpl implements InventoryService {

    private final MenuItemRepository menuItemRepository;
    private final StockReservationRepository reservationRepository;

    // ==========================================
    // 1. RESERVE STOCK / CHANGE QUANTITY / REOPEN
    // ==========================================

    @Override
    @Transactional
    @CacheEvict(value = "menuItems", key = "#request.menuItemId()") // Sahi hai
    public StockReservationResponse reserveStock(
            StockReservationRequest request) {

        validateQuantity(request.quantity());

        if (request.orderId() == null
                || request.orderId().isBlank()
                || request.menuItemId() == null) {
            throw new InvalidReservationException(
                    "Order ID and Menu Item ID are required"
            );
        }

        StockReservation existing = reservationRepository
                .findByOrderIdAndMenuItemId(
                        request.orderId(),
                        request.menuItemId()
                )
                .orElse(null);

        // Existing reservation found
        if (existing != null) {

            // CONFIRMED: cannot change order
            if (existing.getStatus() == ReservationStatus.CONFIRMED) {

                if (existing.getQuantity().equals(request.quantity())) {
                    return toResponse(existing);
                }

                throw new InvalidReservationException(
                        "Confirmed reservation cannot be modified"
                );
            }

            // RESERVED: update quantity automatically
            if (existing.getStatus() == ReservationStatus.RESERVED) {

                return changeReservedQuantity(
                        existing,
                        request.quantity()
                );
            }

            // RELEASED: reopen same reservation
            if (existing.getStatus() == ReservationStatus.RELEASED) {

                MenuItem menuItem = existing.getMenuItem();

                validateAvailableStock(
                        menuItem,
                        request.quantity()
                );

                menuItem.setAvailableQuantity(
                        Math.subtractExact(
                                menuItem.getAvailableQuantity(),
                                request.quantity()
                        )
                );

                existing.setQuantity(request.quantity());
                existing.setStatus(ReservationStatus.RESERVED);

                menuItemRepository.saveAndFlush(menuItem);

                StockReservation saved =
                        reservationRepository.saveAndFlush(existing);

                return toResponse(saved);
            }

            throw new InvalidReservationException(
                    "Unsupported reservation status"
            );
        }

        // New reservation
        MenuItem menuItem = findMenuItem(request.menuItemId());

        validateAvailableStock(menuItem, request.quantity());

        menuItem.setAvailableQuantity(
                Math.subtractExact(
                        menuItem.getAvailableQuantity(),
                        request.quantity()
                )
        );

        menuItemRepository.saveAndFlush(menuItem);

        StockReservation reservation = StockReservation.builder()
                .orderId(request.orderId())
                .menuItem(menuItem)
                .quantity(request.quantity())
                .status(ReservationStatus.RESERVED)
                .build();

        StockReservation saved =
                reservationRepository.saveAndFlush(reservation);

        return toResponse(saved);
    }

    // ==========================================
    // 2. UPDATE RESERVED QUANTITY
    // ==========================================

    @Override
    @Transactional
    @CacheEvict(value = "menuItems", key = "#menuItemId")
    public StockReservationResponse updateReservedQuantity(
            String orderId,
            Long menuItemId,
            Integer newQuantity) {

        validateQuantity(newQuantity);

        StockReservation reservation =
                findReservation(orderId, menuItemId);

        if (reservation.getStatus() != ReservationStatus.RESERVED) {
            throw new InvalidReservationException(
                    "Only RESERVED reservations can be modified"
            );
        }

        return changeReservedQuantity(
                reservation,
                newQuantity
        );
    }

    // ==========================================
    // 3. CONFIRM RESERVATION
    // ==========================================

    @Override
    @Transactional
    @CacheEvict(value = "menuItems", key = "#menuItemId")
    public StockReservationResponse confirmReservation(
            String orderId,
            Long menuItemId) {

        StockReservation reservation =
                findReservation(orderId, menuItemId);

        if (reservation.getStatus() == ReservationStatus.CONFIRMED) {
            return toResponse(reservation);
        }

        if (reservation.getStatus() != ReservationStatus.RESERVED) {
            throw new InvalidReservationException(
                    "Only RESERVED stock can be confirmed"
            );
        }

        reservation.setStatus(ReservationStatus.CONFIRMED);

        StockReservation saved =
                reservationRepository.saveAndFlush(reservation);

        return toResponse(saved);
    }

    // ==========================================
    // 4. RELEASE STOCK
    // ==========================================

    @Override
    @Transactional
    @CacheEvict(value = "menuItems", key = "#request.menuItemId()")
    public StockReservationResponse releaseStock(
            StockReleaseRequest request) {

        StockReservation reservation =
                findReservation(
                        request.orderId(),
                        request.menuItemId()
                );

        // Already released: no double restoration
        if (reservation.getStatus() == ReservationStatus.RELEASED) {
            return toResponse(reservation);
        }

        if (reservation.getStatus() != ReservationStatus.RESERVED) {
            throw new InvalidReservationException(
                    "Only RESERVED stock can be released"
            );
        }

        MenuItem menuItem = reservation.getMenuItem();

        menuItem.setAvailableQuantity(
                Math.addExact(
                        menuItem.getAvailableQuantity(),
                        reservation.getQuantity()
                )
        );

        reservation.setStatus(ReservationStatus.RELEASED);

        menuItemRepository.saveAndFlush(menuItem);

        StockReservation saved =
                reservationRepository.saveAndFlush(reservation);

        return toResponse(saved);
    }

    // ==========================================
    // 5. GET RESERVATIONS BY ORDER ID
    // ==========================================

    @Override
    public List<StockReservationResponse> getReservationsByOrderId(
            String orderId) {

        return reservationRepository.findByOrderId(orderId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    // ==========================================
    // 6. ADD STOCK
    // ==========================================

    @Override
    @Transactional
    @CacheEvict(value = "menuItems", key = "#menuItemId")
    public void addStock(Long menuItemId, Integer quantity) {

        validateQuantity(quantity);

        MenuItem menuItem = findMenuItem(menuItemId);

        menuItem.setAvailableQuantity(
                Math.addExact(
                        menuItem.getAvailableQuantity(),
                        quantity
                )
        );

        menuItemRepository.saveAndFlush(menuItem);
    }

    // ==========================================
    // PRIVATE: CHANGE RESERVED QUANTITY
    // ==========================================

    private StockReservationResponse changeReservedQuantity(
            StockReservation reservation,
            Integer newQuantity) {

        validateQuantity(newQuantity);

        if (reservation.getStatus() != ReservationStatus.RESERVED) {
            throw new InvalidReservationException(
                    "Reservation must be RESERVED to change quantity"
            );
        }

        int oldQuantity = reservation.getQuantity();

        // Same quantity: idempotent
        if (oldQuantity == newQuantity) {
            return toResponse(reservation);
        }

        MenuItem menuItem = reservation.getMenuItem();

        int difference = Math.subtractExact(
                newQuantity,
                oldQuantity
        );

        // Increasing quantity: check only extra stock
        if (difference > 0) {
            validateAvailableStock(menuItem, difference);
        }

        // Increasing: deduct difference
        // Decreasing: restore difference
        menuItem.setAvailableQuantity(
                Math.subtractExact(
                        menuItem.getAvailableQuantity(),
                        difference
                )
        );

        reservation.setQuantity(newQuantity);

        menuItemRepository.saveAndFlush(menuItem);

        StockReservation saved =
                reservationRepository.saveAndFlush(reservation);

        return toResponse(saved);
    }

    // ==========================================
    // PRIVATE: VALIDATE STOCK
    // ==========================================

    private void validateAvailableStock(
            MenuItem menuItem,
            Integer requestedQuantity) {

        validateQuantity(requestedQuantity);

        if (!Boolean.TRUE.equals(menuItem.getActive())) {
            throw new InvalidReservationException(
                    "Menu item is currently inactive"
            );
        }

        if (menuItem.getAvailableQuantity() == null
                || menuItem.getAvailableQuantity() < requestedQuantity) {

            throw new InsufficientStockException(
                    "Insufficient stock. Available: "
                            + menuItem.getAvailableQuantity()
                            + ", Requested: "
                            + requestedQuantity
            );
        }
    }

    // ==========================================
    // PRIVATE: FIND MENU ITEM
    // ==========================================

    private MenuItem findMenuItem(Long id) {

        return menuItemRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Menu item not found with ID: " + id
                        )
                );
    }

    // ==========================================
    // PRIVATE: FIND RESERVATION
    // ==========================================

    private StockReservation findReservation(
            String orderId,
            Long menuItemId) {

        return reservationRepository
                .findByOrderIdAndMenuItemId(orderId, menuItemId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Reservation not found for order: "
                                        + orderId
                                        + " and menu item: "
                                        + menuItemId
                        )
                );
    }

    // ==========================================
    // PRIVATE: VALIDATE QUANTITY
    // ==========================================

    private void validateQuantity(Integer quantity) {

        if (quantity == null || quantity <= 0) {
            throw new InvalidReservationException(
                    "Quantity must be greater than zero"
            );
        }
    }

    // ==========================================
    // PRIVATE: RESPONSE MAPPER
    // ==========================================

    private StockReservationResponse toResponse(
            StockReservation reservation) {

        return new StockReservationResponse(
                reservation.getId(),
                reservation.getOrderId(),
                reservation.getMenuItem().getId(),
                reservation.getQuantity(),
                reservation.getStatus(),
                reservation.getCreatedAt()
        );
    }
}
