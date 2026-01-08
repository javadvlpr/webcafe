package org.codewithua.webapplicationmain.payload;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class UpdateOrderStatusRequest {
    
    @NotBlank(message = "Status is required")
    private String status; // PENDING, CONFIRMED, PREPARING, READY, IN_DELIVERY, COMPLETED, CANCELLED
}
