package org.codewithua.webapplicationmain.service;

import lombok.RequiredArgsConstructor;
import org.codewithua.webapplicationmain.entity.*;
import org.codewithua.webapplicationmain.payload.CreateOrderRequest;
import org.codewithua.webapplicationmain.payload.OrderResponse;
import org.codewithua.webapplicationmain.repository.CartItemRepository;
import org.codewithua.webapplicationmain.repository.OrderRepository;
import org.codewithua.webapplicationmain.repository.UserRepository;
import org.codewithua.webapplicationmain.service.impl.CurrencyService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.persistence.EntityNotFoundException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {

    private final OrderRepository orderRepository;
    private final UserRepository userRepository;
    private final CartItemRepository cartItemRepository;
    private final CurrencyService currencyService;
    private final CountryService countryService;

    @Override
    @Transactional
    public OrderResponse createOrder(Long userId, CreateOrderRequest request) {
        // 1. Get user
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new EntityNotFoundException("User with id " + userId + " not found"));

        // 2. Get cart items
        List<CartItem> cartItems = cartItemRepository.findAllByUserId(userId);
        if (cartItems.isEmpty()) {
            throw new IllegalStateException("Cannot create order: cart is empty");
        }

        // 3. Get country and currency
        Country country = countryService.getCountryByCode(request.getCountryCode());
        String currency = currencyService.getCurrencyForCountry(request.getCountryCode());

        // 4. Calculate subtotal (cartItem.getUnitPrice() already includes VAT and conversion)
        BigDecimal subtotal = cartItems.stream()
                .map(item -> {
                    BigDecimal price = item.getUnitPrice();
                    return price.multiply(BigDecimal.valueOf(item.getQuantity()));
                })
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(2, RoundingMode.HALF_UP);

        // 5. Calculate delivery charge (convert to local currency with VAT)
        BigDecimal deliveryCharge = BigDecimal.ZERO;
        if ("DELIVERY".equalsIgnoreCase(request.getFulfillmentType())) {
            // Get delivery fee from request or default calculation
            BigDecimal deliveryBaseUSD = BigDecimal.valueOf(5.00); // Default, should come from DeliveryZone in future
            BigDecimal converted = currencyService.convertBasePrice(deliveryBaseUSD, country);
            deliveryCharge = currencyService.calculateFinalPrice(converted, country.getVat());
        }

        // 6. Apply promocode discount
        BigDecimal discount = BigDecimal.ZERO;
        String promocode = request.getPromocode();
        if (promocode != null && !promocode.isBlank()) {
            // Simple discount logic - should be enhanced with Promocode entity lookup
            if ("SAVE10".equalsIgnoreCase(promocode)) {
                discount = subtotal.multiply(BigDecimal.valueOf(0.10)).setScale(2, RoundingMode.HALF_UP);
            } else if ("SAVE20".equalsIgnoreCase(promocode)) {
                discount = subtotal.multiply(BigDecimal.valueOf(0.20)).setScale(2, RoundingMode.HALF_UP);
            }
        }

        // 7. Calculate total (VAT already included in subtotal and deliveryCharge)
        // VAT amount for reporting purposes only
        BigDecimal vatRate = BigDecimal.valueOf(country.getVat()).divide(BigDecimal.valueOf(100), 4, RoundingMode.HALF_UP);
        BigDecimal totalWithVat = subtotal.add(deliveryCharge).subtract(discount);
        BigDecimal vatAmount = totalWithVat.divide(BigDecimal.ONE.add(vatRate), 4, RoundingMode.HALF_UP).multiply(vatRate).setScale(2, RoundingMode.HALF_UP);

        // 8. Calculate total
        BigDecimal total = totalWithVat;

        // 9. Create Order entity
        Order order = Order.builder()
                .user(user)
                .orderNumber(generateOrderNumber())
                .status(Order.OrderStatus.PENDING)
                .fulfillmentType(Order.FulfillmentType.valueOf(request.getFulfillmentType().toUpperCase()))
                .fulfillmentDateTime(request.getFulfillmentDateTime())
                .deliveryAddress(request.getDeliveryAddress())
                .deliveryZone(request.getDeliveryZone())
                .deliveryFee(deliveryCharge)
                .pickupLocation(request.getPickupLocation())
                .pickupAddress(request.getPickupAddress())
                .customerName(request.getCustomerName())
                .customerPhone(request.getCustomerPhone())
                .customerEmail(request.getCustomerEmail())
                .subtotal(subtotal)
                .deliveryCharge(deliveryCharge)
                .discount(discount)
                .promocode(promocode)
                .vatAmount(vatAmount)
                .total(total)
                .currency(currency)
                .countryCode(request.getCountryCode())
                .notes(request.getNotes())
                .paymentMethod(request.getPaymentMethod())
                .paymentStatus("PENDING")
                .build();

        // 10. Create OrderItem entities from cart (use cartItem.getUnitPrice() which includes VAT and conversion)
        List<OrderItem> orderItems = new ArrayList<>();
        for (CartItem cartItem : cartItems) {
            Product product = cartItem.getProduct();
            BigDecimal unitPrice = cartItem.getUnitPrice();
            BigDecimal itemTotal = unitPrice.multiply(BigDecimal.valueOf(cartItem.getQuantity()));

            OrderItem orderItem = OrderItem.builder()
                    .order(order)
                    .product(product)
                    .productName(product.getName())
                    .productImage(product.getImage())
                    .quantity(cartItem.getQuantity())
                    .unitPrice(unitPrice)
                    .totalPrice(itemTotal)
                    .selectedModifiers(cartItem.getSelectedModifiers())
                    .currency(currency)
                    .build();

            orderItems.add(orderItem);
        }

        order.setItems(orderItems);

        // 11. Save order
        Order savedOrder = orderRepository.save(order);

        // 12. Clear user's cart
        cartItemRepository.deleteAll(cartItems);

        // 13. Convert to response
        return convertToResponse(savedOrder);
    }

    @Override
    @Transactional(readOnly = true)
    public List<OrderResponse> getUserOrders(Long userId) {
        List<Order> orders = orderRepository.findAllByUserIdOrderByCreatedAtDesc(userId);
        return orders.stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public OrderResponse getOrderById(Long userId, Long orderId) {
        Order order = orderRepository.findByUserIdAndOrderId(userId, orderId)
                .orElseThrow(() -> new EntityNotFoundException("Order with id " + orderId + " not found"));
        return convertToResponse(order);
    }

    @Override
    @Transactional
    public OrderResponse updateOrderStatus(Long orderId, String newStatus) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new EntityNotFoundException("Order with id " + orderId + " not found"));

        Order.OrderStatus status = Order.OrderStatus.valueOf(newStatus.toUpperCase());
        order.setStatus(status);

        if (status == Order.OrderStatus.COMPLETED) {
            order.setCompletedAt(LocalDateTime.now());
        }

        Order updatedOrder = orderRepository.save(order);
        return convertToResponse(updatedOrder);
    }

    @Override
    @Transactional(readOnly = true)
    public List<OrderResponse> getOrdersByStatus(String status) {
        Order.OrderStatus orderStatus = Order.OrderStatus.valueOf(status.toUpperCase());
        List<Order> orders = orderRepository.findAllByStatusOrderByCreatedAtDesc(orderStatus);
        return orders.stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    /**
     * Generate unique order number
     * Format: ORD-YYYYMMDD-####
     */
    private String generateOrderNumber() {
        String datePart = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        long count = orderRepository.count() + 1;
        return String.format("ORD-%s-%04d", datePart, count);
    }

    /**
     * Convert Order entity to OrderResponse DTO
     */
    private OrderResponse convertToResponse(Order order) {
        List<OrderResponse.OrderItemResponse> itemResponses = order.getItems().stream()
                .map(item -> OrderResponse.OrderItemResponse.builder()
                        .itemId(item.getId())
                        .productId(item.getProduct().getId())
                        .productName(item.getProductName())
                        .productImage(item.getProductImage())
                        .quantity(item.getQuantity())
                        .unitPrice(item.getUnitPrice())
                        .totalPrice(item.getTotalPrice())
                        .selectedModifiers(item.getSelectedModifiers())
                        .currency(item.getCurrency())
                        .build())
                .collect(Collectors.toList());

        return OrderResponse.builder()
                .orderId(order.getId())
                .orderNumber(order.getOrderNumber())
                .status(order.getStatus().name())
                .fulfillmentType(order.getFulfillmentType().name())
                .fulfillmentDateTime(order.getFulfillmentDateTime())
                .deliveryAddress(order.getDeliveryAddress())
                .deliveryZone(order.getDeliveryZone())
                .deliveryFee(order.getDeliveryFee())
                .pickupLocation(order.getPickupLocation())
                .pickupAddress(order.getPickupAddress())
                .customerName(order.getCustomerName())
                .customerPhone(order.getCustomerPhone())
                .customerEmail(order.getCustomerEmail())
                .subtotal(order.getSubtotal())
                .deliveryCharge(order.getDeliveryCharge())
                .discount(order.getDiscount())
                .promocode(order.getPromocode())
                .vatAmount(order.getVatAmount())
                .total(order.getTotal())
                .currency(order.getCurrency())
                .countryCode(order.getCountryCode())
                .notes(order.getNotes())
                .paymentMethod(order.getPaymentMethod())
                .paymentStatus(order.getPaymentStatus())
                .items(itemResponses)
                .createdAt(order.getCreatedAt())
                .updatedAt(order.getUpdatedAt())
                .completedAt(order.getCompletedAt())
                .build();
    }
}
