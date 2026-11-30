
package com.smartqueue.menu.repository;

import com.smartqueue.menu.entity.StockReservation;
import com.smartqueue.menu.enums.ReservationStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface StockReservationRepository
        extends JpaRepository<StockReservation, Long> {

    Optional<StockReservation> findByOrderIdAndMenuItemId(
            String orderId,
            Long menuItemId
    );

    boolean existsByOrderIdAndMenuItemId(
            String orderId,
            Long menuItemId
    );

    List<StockReservation> findByOrderId(String orderId);

    List<StockReservation> findByStatus(ReservationStatus status);
}
