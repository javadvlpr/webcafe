package org.codewithua.webapplicationmain.service;

import org.codewithua.webapplicationmain.entity.Order;
import org.codewithua.webapplicationmain.payload.CreateOrderRequest;
import org.codewithua.webapplicationmain.payload.OrderResponse;
import java.util.List;

public interface OrderService {
    
    /**
     * Create a new order from user's cart
     */
    OrderResponse createOrder(Long userId, CreateOrderRequest request);
    
    /**
     * Get all orders for a user
     */
    List<OrderResponse> getUserOrders(Long userId);
    
    /**
     * Get specific order by ID (with user security check)
     */
    OrderResponse getOrderById(Long userId, Long orderId);
    
    /**
     * Update order status (admin operation)
     */
    OrderResponse updateOrderStatus(Long orderId, String newStatus);
    
    /**
     * Get all orders by status (admin operation)
     */
    List<OrderResponse> getOrdersByStatus(String status);
}
