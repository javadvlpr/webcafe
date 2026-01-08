package org.codewithua.webapplicationmain.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Entity
@Table(name = "table_bookings")
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Builder
public class TableBooking {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "pickup_location_id", nullable = false)
    private PickupLocation pickupLocation;
    
    @Column(name = "booking_number", unique = true, nullable = false)
    private String bookingNumber;
    
    @Column(name = "booking_date", nullable = false)
    private LocalDate bookingDate;
    
    @Column(name = "booking_time", nullable = false)
    private LocalTime bookingTime;
    
    @Column(name = "guests", nullable = false)
    private Integer guests;
    
    @Column(name = "table_number", nullable = false)
    private Integer tableNumber;
    
    @Column(name = "status", nullable = false)
    @Enumerated(EnumType.STRING)
    private BookingStatus status;
    
    @Column(name = "special_requests", length = 500)
    private String specialRequests;
    
    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;
    
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        if (status == null) {
            status = BookingStatus.PENDING;
        }
        if (bookingNumber == null) {
            bookingNumber = generateBookingNumber();
        }
    }
    
    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
    
    private String generateBookingNumber() {
        return "BK-" + System.currentTimeMillis() + "-" + 
               Long.toHexString(System.nanoTime()).toUpperCase().substring(0, 6);
    }
    
    public enum BookingStatus {
        PENDING,
        CONFIRMED,
        SEATED,
        COMPLETED,
        CANCELLED,
        NO_SHOW
    }
}
