package org.codewithua.webapplicationmain.repository;

import org.codewithua.webapplicationmain.entity.TableBooking;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

public interface TableBookingRepository extends JpaRepository<TableBooking, Long> {
    
    // Find bookings by user
    List<TableBooking> findByUserIdOrderByBookingDateDescBookingTimeDesc(Long userId);
    
    // Find by booking number
    Optional<TableBooking> findByBookingNumber(String bookingNumber);
    
    // Check if table is available at specific time
    @Query("SELECT COUNT(b) FROM TableBooking b WHERE b.pickupLocation.id = :locationId " +
           "AND b.bookingDate = :date AND b.bookingTime = :time AND b.tableNumber = :tableNumber " +
           "AND b.status IN ('PENDING', 'CONFIRMED', 'SEATED')")
    long countConflictingBookings(@Param("locationId") Long locationId, 
                                   @Param("date") LocalDate date,
                                   @Param("time") LocalTime time,
                                   @Param("tableNumber") Integer tableNumber);
    
    // Get all bookings for a venue on specific date
    @Query("SELECT b FROM TableBooking b WHERE b.pickupLocation.id = :locationId " +
           "AND b.bookingDate = :date AND b.status IN ('PENDING', 'CONFIRMED', 'SEATED') " +
           "ORDER BY b.bookingTime")
    List<TableBooking> findActiveBookingsByLocationAndDate(@Param("locationId") Long locationId,
                                                             @Param("date") LocalDate date);
    
    // Get bookings by status
    List<TableBooking> findByStatusOrderByBookingDateDescBookingTimeDesc(TableBooking.BookingStatus status);
    
    // Get upcoming bookings for user
    @Query("SELECT b FROM TableBooking b WHERE b.user.id = :userId " +
           "AND (b.bookingDate > :today OR (b.bookingDate = :today AND b.bookingTime >= :now)) " +
           "AND b.status IN ('PENDING', 'CONFIRMED') " +
           "ORDER BY b.bookingDate, b.bookingTime")
    List<TableBooking> findUpcomingBookingsByUser(@Param("userId") Long userId,
                                                    @Param("today") LocalDate today,
                                                    @Param("now") LocalTime now);
}
