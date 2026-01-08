package org.codewithua.webapplicationmain.payload;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class CreateOrderRequest {

    @NotBlank(message = "Fulfillment type is required")
    private String fulfillmentType; // "DELIVERY" or "PICKUP"
    
    @NotNull(message = "Fulfillment date/time is required")
    private LocalDateTime fulfillmentDateTime;
    
    // Delivery info (required if fulfillmentType = DELIVERY)
    private String deliveryAddress;
    private String deliveryZone;
    
    // Pickup info (required if fulfillmentType = PICKUP)
    private String pickupLocation;
    private String pickupAddress;
    
    // Customer info
    @NotBlank(message = "Customer name is required")
    private String customerName;
    
    @NotBlank(message = "Customer phone is required")
    private String customerPhone;
    
    private String customerEmail;
    
    // Payment info
    @NotBlank(message = "Payment method is required")
    private String paymentMethod;
    
    // Optional
    private String promocode;
    private String notes;
    
    // Country context
    @NotBlank(message = "Country code is required")
    private String countryCode;
}
