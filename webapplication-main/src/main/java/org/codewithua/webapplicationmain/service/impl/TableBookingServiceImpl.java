package org.codewithua.webapplicationmain.service.impl;

import lombok.RequiredArgsConstructor;
import org.codewithua.webapplicationmain.entity.PickupLocation;
import org.codewithua.webapplicationmain.entity.TableBooking;
import org.codewithua.webapplicationmain.entity.User;
import org.codewithua.webapplicationmain.payload.BookingRequest;
import org.codewithua.webapplicationmain.repository.PickupLocationRepository;
import org.codewithua.webapplicationmain.repository.TableBookingRepository;
import org.codewithua.webapplicationmain.repository.UserRepository;
import org.codewithua.webapplicationmain.service.TableBookingService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TableBookingServiceImpl implements TableBookingService {
    
    private final TableBookingRepository bookingRepository;
    private final UserRepository userRepository;
    private final PickupLocationRepository pickupLocationRepository;
    
    private static final int MAX_TABLES = 8; // Total tables in restaurant
    
    @Override
    @Transactional
    public TableBooking createBooking(BookingRequest request, Long userId) {
        // Validate user
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        // Validate location
        PickupLocation location = pickupLocationRepository.findById(request.getLocationId())
                .orElseThrow(() -> new RuntimeException("Location not found"));
        
        // Parse date and time
        LocalDate bookingDate = LocalDate.parse(request.getBookingDate());
        LocalTime bookingTime = LocalTime.parse(request.getBookingTime());
        
        // Validate booking date is not in the past
        if (bookingDate.isBefore(LocalDate.now())) {
            throw new RuntimeException("Cannot book for past dates");
        }
        
        if (bookingDate.equals(LocalDate.now()) && bookingTime.isBefore(LocalTime.now())) {
            throw new RuntimeException("Cannot book for past times");
        }
        
        // Check for conflicts
        long conflicts = bookingRepository.countConflictingBookings(
                location.getId(), 
                bookingDate, 
                bookingTime, 
                request.getTableNumber()
        );
        
        if (conflicts > 0) {
            throw new RuntimeException("Table " + request.getTableNumber() + 
                    " is already booked for this time slot");
        }
        
        // Create booking
        TableBooking booking = TableBooking.builder()
                .user(user)
                .pickupLocation(location)
                .bookingDate(bookingDate)
                .bookingTime(bookingTime)
                .guests(request.getGuests())
                .tableNumber(request.getTableNumber())
                .specialRequests(request.getSpecialRequests())
                .status(TableBooking.BookingStatus.CONFIRMED)
                .build();
        
        return bookingRepository.save(booking);
    }
    
    @Override
    public TableBooking getBookingById(Long id, Long userId) {
        TableBooking booking = bookingRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Booking not found"));
        
        // Verify booking belongs to user
        if (!booking.getUser().getId().equals(userId)) {
            throw new RuntimeException("Unauthorized access to booking");
        }
        
        return booking;
    }
    
    @Override
    public TableBooking getBookingByNumber(String bookingNumber, Long userId) {
        TableBooking booking = bookingRepository.findByBookingNumber(bookingNumber)
                .orElseThrow(() -> new RuntimeException("Booking not found"));
        
        // Verify booking belongs to user
        if (!booking.getUser().getId().equals(userId)) {
            throw new RuntimeException("Unauthorized access to booking");
        }
        
        return booking;
    }
    
    @Override
    public List<TableBooking> getUserBookings(Long userId) {
        return bookingRepository.findByUserIdOrderByBookingDateDescBookingTimeDesc(userId);
    }
    
    @Override
    public List<TableBooking> getUpcomingBookings(Long userId) {
        return bookingRepository.findUpcomingBookingsByUser(
                userId, 
                LocalDate.now(), 
                LocalTime.now()
        );
    }
    
    @Override
    @Transactional
    public TableBooking cancelBooking(Long bookingId, Long userId) {
        TableBooking booking = getBookingById(bookingId, userId);
        
        // Check if booking can be cancelled
        if (booking.getStatus() == TableBooking.BookingStatus.CANCELLED) {
            throw new RuntimeException("Booking is already cancelled");
        }
        
        if (booking.getStatus() == TableBooking.BookingStatus.COMPLETED) {
            throw new RuntimeException("Cannot cancel completed booking");
        }
        
        // Check if booking is in the past
        LocalDate today = LocalDate.now();
        LocalTime now = LocalTime.now();
        
        if (booking.getBookingDate().isBefore(today) ||
            (booking.getBookingDate().equals(today) && booking.getBookingTime().isBefore(now))) {
            throw new RuntimeException("Cannot cancel past bookings");
        }
        
        booking.setStatus(TableBooking.BookingStatus.CANCELLED);
        return bookingRepository.save(booking);
    }
    
    @Override
    public List<Integer> getAvailableTables(Long locationId, LocalDate date, String time) {
        LocalTime bookingTime = LocalTime.parse(time);
        
        // Get all bookings for this location and date
        List<TableBooking> existingBookings = bookingRepository
                .findActiveBookingsByLocationAndDate(locationId, date);
        
        // Get booked tables for this specific time
        List<Integer> bookedTables = existingBookings.stream()
                .filter(b -> b.getBookingTime().equals(bookingTime))
                .map(TableBooking::getTableNumber)
                .collect(Collectors.toList());
        
        // Generate list of available tables
        List<Integer> availableTables = new ArrayList<>();
        for (int i = 1; i <= MAX_TABLES; i++) {
            if (!bookedTables.contains(i)) {
                availableTables.add(i);
            }
        }
        
        return availableTables;
    }
    
    // Admin methods
    @Override
    public List<TableBooking> getAllBookings() {
        return bookingRepository.findAll();
    }
    
    @Override
    @Transactional
    public TableBooking updateBookingStatus(Long bookingId, TableBooking.BookingStatus status) {
        TableBooking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new RuntimeException("Booking not found"));
        
        booking.setStatus(status);
        return bookingRepository.save(booking);
    }
    
    @Override
    public List<TableBooking> getBookingsByStatus(TableBooking.BookingStatus status) {
        return bookingRepository.findByStatusOrderByBookingDateDescBookingTimeDesc(status);
    }
}
