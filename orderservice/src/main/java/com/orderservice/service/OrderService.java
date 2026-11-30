
package com.orderservice.service;

import com.orderservice.dto.request.CreateOrderRequest;
import com.orderservice.dto.request.UpdateOrderStatusRequest;
import com.orderservice.dto.response.OrderResponse;

import java.util.List;

public interface OrderService {

    OrderResponse createOrder(CreateOrderRequest request);

    OrderResponse getOrderById(Long orderId);

    List<OrderResponse> getOrdersByCustomer(Long customerId);

    List<OrderResponse> getAllOrders();

    OrderResponse updateOrderStatus(
            Long orderId,
            UpdateOrderStatusRequest request
    );

    OrderResponse cancelOrder(Long orderId);
}
