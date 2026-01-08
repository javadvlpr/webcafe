package org.codewithua.webapplicationmain.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.codewithua.webapplicationmain.entity.User;
import org.codewithua.webapplicationmain.payload.CreateOrderRequest;
import org.codewithua.webapplicationmain.payload.OrderResponse;
import org.codewithua.webapplicationmain.payload.UpdateOrderStatusRequest;
import org.codewithua.webapplicationmain.service.OrderService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
@PreAuthorize("isAuthenticated()")
public class OrderController {

    private final OrderService orderService;

    /**
     * Create a new order from user's cart
     * POST /api/orders
     */
    @PostMapping
    public ResponseEntity<OrderResponse> createOrder(
            @AuthenticationPrincipal User user,
            @Valid @RequestBody CreateOrderRequest request) {
        
        OrderResponse order = orderService.createOrder(user.getId(), request);
        return ResponseEntity.ok(order);
    }

    /**
     * Get all orders for current user
     * GET /api/orders
     */
    @GetMapping
    public ResponseEntity<List<OrderResponse>> getUserOrders(@AuthenticationPrincipal User user) {
        List<OrderResponse> orders = orderService.getUserOrders(user.getId());
        return ResponseEntity.ok(orders);
    }

    /**
     * Get specific order by ID
     * GET /api/orders/{id}
     */
    @GetMapping("/{id}")
    public ResponseEntity<OrderResponse> getOrderById(
            @AuthenticationPrincipal User user,
            @PathVariable Long id) {
        
        OrderResponse order = orderService.getOrderById(user.getId(), id);
        return ResponseEntity.ok(order);
    }

    /**
     * Update order status (Admin only)
     * PUT /api/orders/{id}/status
     */
    @PutMapping("/{id}/status")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<OrderResponse> updateOrderStatus(
            @PathVariable Long id,
            @Valid @RequestBody UpdateOrderStatusRequest request) {
        
        OrderResponse order = orderService.updateOrderStatus(id, request.getStatus());
        return ResponseEntity.ok(order);
    }

    /**
     * Get all orders by status (Admin only)
     * GET /api/orders/status/{status}
     */
    @GetMapping("/status/{status}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<OrderResponse>> getOrdersByStatus(@PathVariable String status) {
        List<OrderResponse> orders = orderService.getOrdersByStatus(status);
        return ResponseEntity.ok(orders);
    }
}
