package org.codewithua.webapplicationmain.service;

import org.codewithua.webapplicationmain.entity.TableBooking;
import org.codewithua.webapplicationmain.payload.BookingRequest;

import java.time.LocalDate;
import java.util.List;

public interface TableBookingService {
    TableBooking createBooking(BookingRequest request, Long userId);
    TableBooking getBookingById(Long id, Long userId);
    TableBooking getBookingByNumber(String bookingNumber, Long userId);
    List<TableBooking> getUserBookings(Long userId);
    List<TableBooking> getUpcomingBookings(Long userId);
    TableBooking cancelBooking(Long bookingId, Long userId);
    List<Integer> getAvailableTables(Long locationId, LocalDate date, String time);
    
    // Admin methods
    List<TableBooking> getAllBookings();
    TableBooking updateBookingStatus(Long bookingId, TableBooking.BookingStatus status);
    List<TableBooking> getBookingsByStatus(TableBooking.BookingStatus status);
}
