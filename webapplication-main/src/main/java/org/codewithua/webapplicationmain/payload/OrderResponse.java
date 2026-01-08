package org.codewithua.webapplicationmain.payload;

import lombok.Builder;
import lombok.Data;
import org.codewithua.webapplicationmain.entity.Order;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
public class OrderResponse {

    private Long orderId;
    private String orderNumber;
    private String status;
    private String fulfillmentType;
    private LocalDateTime fulfillmentDateTime;
    
    // Delivery info
    private String deliveryAddress;
    private String deliveryZone;
    private BigDecimal deliveryFee;
    
    // Pickup info
    private String pickupLocation;
    private String pickupAddress;
    
    // Customer info
    private String customerName;
    private String customerPhone;
    private String customerEmail;
    
    // Financial info
    private BigDecimal subtotal;
    private BigDecimal deliveryCharge;
    private BigDecimal discount;
    private String promocode;
    private BigDecimal vatAmount;
    private BigDecimal total;
    private String currency;
    
    // Other info
    private String countryCode;
    private String notes;
    private String paymentMethod;
    private String paymentStatus;
    
    // Items
    private List<OrderItemResponse> items;
    
    // Timestamps
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private LocalDateTime completedAt;

    @Data
    @Builder
    public static class OrderItemResponse {
        private Long itemId;
        private Long productId;
        private String productName;
        private String productImage;
        private Integer quantity;
        private BigDecimal unitPrice;
        private BigDecimal totalPrice;
        private List<String> selectedModifiers;
        private String currency;
    }
}
