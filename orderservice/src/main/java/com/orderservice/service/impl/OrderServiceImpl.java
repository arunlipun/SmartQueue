package com.orderservice.service.impl;

import com.orderservice.client.MenuClient;
import com.orderservice.dto.request.*;
import com.orderservice.dto.response.*;
import com.orderservice.entity.Order;
import com.orderservice.entity.OrderItem;
import com.orderservice.enums.OrderStatus;
import com.orderservice.exception.ResourceNotFoundException;
import com.orderservice.mapper.OrderMapper;
import com.orderservice.repository.OrderRepository;
import com.orderservice.service.OrderService;

import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.*;

@Service
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {

    private final OrderRepository orderRepository;
    private final OrderMapper orderMapper;
    private final MenuClient menuClient;

    @Override
    @Transactional
    public OrderResponse createOrder(CreateOrderRequest request) {

        Order order = new Order();
        order.setCustomerId(request.customerId());
        order.setStatus(OrderStatus.PENDING);

        BigDecimal total = BigDecimal.ZERO;
        Set<Long> menuItemIds = new HashSet<>();

        for (OrderItemRequest itemRequest : request.items()) {

            if (!menuItemIds.add(itemRequest.menuItemId())) {
                throw new IllegalArgumentException(
                        "Duplicate menu item: " + itemRequest.menuItemId()
                );
            }

            MenuItemResponse menuItem =
                    menuClient.getMenuItem(itemRequest.menuItemId());

            if (!Boolean.TRUE.equals(menuItem.active())) {
                throw new IllegalStateException(
                        "Menu item is not available: " + menuItem.id()
                );
            }

            if (menuItem.price() == null
                    || menuItem.price().signum() < 0) {
                throw new IllegalStateException(
                        "Invalid menu item price: " + menuItem.id()
                );
            }

            OrderItem orderItem = new OrderItem();
            orderItem.setMenuItemId(menuItem.id());
            orderItem.setItemName(menuItem.name());
            orderItem.setQuantity(itemRequest.quantity());
            orderItem.setUnitPrice(menuItem.price());

            BigDecimal subtotal = menuItem.price().multiply(
                    BigDecimal.valueOf(itemRequest.quantity())
            );

            orderItem.setSubtotal(subtotal);
            order.addItem(orderItem);

            total = total.add(subtotal);
        }

        order.setTotalAmount(total);

        // Save first to generate a unique order ID.
        Order savedOrder = orderRepository.saveAndFlush(order);
        String reservationOrderId = savedOrder.getId().toString();

        List<Long> attemptedItems = new ArrayList<>();

        try {
            for (OrderItem item : savedOrder.getItems()) {

                // Record before calling: the remote call may succeed
                // even if its response is lost.
                attemptedItems.add(item.getMenuItemId());

                menuClient.reserveStock(
                        new StockReservationRequest(
                                reservationOrderId,
                                item.getMenuItemId(),
                                item.getQuantity()
                        )
                );
            }

            // Stock reserved. Confirmation can happen later
            // through the order status workflow.
            return orderMapper.toResponse(savedOrder);

        } catch (Exception exception) {

            boolean cleanupFailed = false;

            for (Long menuItemId : attemptedItems) {
                try {
                    menuClient.releaseStock(
                            new StockReleaseRequest(
                                    reservationOrderId,
                                    menuItemId
                            )
                    );
                } catch (Exception cleanupException) {
                    cleanupFailed = true;
                }
            }

            if (cleanupFailed) {
                throw new IllegalStateException(
                        "Stock reservation failed and cleanup was incomplete "
                                + "for order " + reservationOrderId
                                + ". Manual reconciliation is required.",
                        exception
                );
            }

            throw new IllegalStateException(
                    "Unable to reserve stock for order "
                            + reservationOrderId,
                    exception
            );
        }
    }

//    @Override
//    @Transactional(readOnly = true)
//    public OrderResponse getOrderById(Long orderId) {
//
//        Order order = findOrder(orderId);
//        return orderMapper.toResponse(order);
//    }



    @Override
    @Transactional(readOnly = true)
    public OrderResponse getOrderById(Long orderId) {

        Order order = findOrder(orderId);

        // 1. Current logged-in user ki details nikaalo
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();

        if (auth == null || !auth.isAuthenticated()) {
            throw new AccessDeniedException("User is not authenticated");
        }

        String currentRole = auth.getAuthorities().iterator().next().getAuthority();
        String currentUsername = auth.getName(); // Ye JWT se aaya hai (X-Auth-User)

        // 2. Agar user normal USER hai, toh check karo ki kya ye order uska hai?
        if ("ROLE_USER".equals(currentRole)) {

            // YAHAN AAPKO LOGIC LAGANI HAI:
            // Kyunki JWT mein username hai aur Order mein customerId (Long) hai,
            // aapko dono ko compare karna hoga.

            // Agar aapke Order entity mein customerId ke bajaye username save hota,
            // toh code aisa hota: if (!order.getCustomerName().equals(currentUsername))

            // Abhi ke liye, main maan ke chal raha hoon ki aapke paas OrderResponse mein customerId hai:
            if (!order.getCustomerId().toString().equals(currentUsername)) {
                // Agar match nahi hua, toh Access Denied
                throw new AccessDeniedException("You do not have permission to view this order");
            }
        }

        // Admin aur Kitchen ke liye koi check nahi, wo sabka order dekh sakte hain.
        return orderMapper.toResponse(order);
    }



    @Override
    @Transactional(readOnly = true)
    public List<OrderResponse> getOrdersByCustomer(Long customerId) {

        return orderRepository
                .findByCustomerIdOrderByCreatedAtDesc(customerId)
                .stream()
                .map(orderMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<OrderResponse> getAllOrders() {

        return orderRepository.findAll()
                .stream()
                .map(orderMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional
    public OrderResponse updateOrderStatus(
            Long orderId,
            UpdateOrderStatusRequest request
    ) {

        Order order = findOrder(orderId);

        OrderStatus current = order.getStatus();
        OrderStatus next = request.status();

        if (next == OrderStatus.CANCELLED) {
            throw new IllegalArgumentException(
                    "Use the cancel order API"
            );
        }

        boolean validTransition = switch (current) {
            case PENDING -> next == OrderStatus.CONFIRMED;
            case CONFIRMED -> next == OrderStatus.PREPARING;
            case PREPARING -> next == OrderStatus.READY;
            case READY -> next == OrderStatus.COMPLETED;
            default -> false;
        };

        if (!validTransition) {
            throw new IllegalStateException(
                    "Invalid order status transition: "
                            + current + " -> " + next
            );
        }

        if (next == OrderStatus.CONFIRMED) {

            for (OrderItem item : order.getItems()) {
                menuClient.confirmReservation(
                        orderId.toString(),
                        item.getMenuItemId()
                );
            }
        }

        order.setStatus(next);

        return orderMapper.toResponse(orderRepository.save(order));
    }

    @Override
    @Transactional
    public OrderResponse cancelOrder(Long orderId) {

        Order order = findOrder(orderId);


        // User apna order cancel kar raha hai ya kisi aur ka?
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String currentRole = auth.getAuthorities().iterator().next().getAuthority();
        // if ("ROLE_USER".equals(currentRole) && order doesn't belong to user) { throw AccessDeniedException; }





        if (order.getStatus() != OrderStatus.PENDING) {
            throw new IllegalStateException(
                    "Only PENDING orders can be cancelled"
            );
        }

        for (OrderItem item : order.getItems()) {
            menuClient.releaseStock(
                    new StockReleaseRequest(
                            orderId.toString(),
                            item.getMenuItemId()
                    )
            );
        }

        order.setStatus(OrderStatus.CANCELLED);

        return orderMapper.toResponse(orderRepository.save(order));
    }

    private Order findOrder(Long orderId) {
        return orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Order not found: " + orderId
                ));
    }
}
