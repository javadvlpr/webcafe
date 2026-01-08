package org.codewithua.webapplicationmain.payload;

import jakarta.validation.constraints.*;
import lombok.Data;

@Data
public class BookingRequest {
    @NotNull(message = "Location ID is required")
    private Long locationId;
    
    @NotNull(message = "Booking date is required")
    @Pattern(regexp = "\\d{4}-\\d{2}-\\d{2}", message = "Date must be in format YYYY-MM-DD")
    private String bookingDate;
    
    @NotNull(message = "Booking time is required")
    @Pattern(regexp = "\\d{2}:\\d{2}", message = "Time must be in format HH:MM")
    private String bookingTime;
    
    @NotNull(message = "Number of guests is required")
    @Min(value = 1, message = "At least 1 guest is required")
    @Max(value = 12, message = "Maximum 12 guests allowed")
    private Integer guests;
    
    @NotNull(message = "Table number is required")
    @Min(value = 1, message = "Invalid table number")
    private Integer tableNumber;
    
    @Size(max = 500, message = "Special requests cannot exceed 500 characters")
    private String specialRequests;
}
