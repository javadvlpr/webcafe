package org.codewithua.webapplicationmain.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.codewithua.webapplicationmain.entity.TableBooking;
import org.codewithua.webapplicationmain.payload.BookingRequest;
import org.codewithua.webapplicationmain.service.TableBookingService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/bookings")
@CrossOrigin(origins = "http://localhost:3000")
@RequiredArgsConstructor
public class TableBookingController {
    
    private final TableBookingService bookingService;
    
    @PostMapping
    public ResponseEntity<TableBooking> createBooking(
            @Valid @RequestBody BookingRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {
        
        Long userId = extractUserId(userDetails);
        TableBooking booking = bookingService.createBooking(request, userId);
        return ResponseEntity.status(HttpStatus.CREATED).body(booking);
    }
    
    @GetMapping
    public ResponseEntity<List<TableBooking>> getUserBookings(
            @AuthenticationPrincipal UserDetails userDetails) {
        
        Long userId = extractUserId(userDetails);
        List<TableBooking> bookings = bookingService.getUserBookings(userId);
        return ResponseEntity.ok(bookings);
    }
    
    @GetMapping("/upcoming")
    public ResponseEntity<List<TableBooking>> getUpcomingBookings(
            @AuthenticationPrincipal UserDetails userDetails) {
        
        Long userId = extractUserId(userDetails);
        List<TableBooking> bookings = bookingService.getUpcomingBookings(userId);
        return ResponseEntity.ok(bookings);
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<TableBooking> getBookingById(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails userDetails) {
        
        Long userId = extractUserId(userDetails);
        TableBooking booking = bookingService.getBookingById(id, userId);
        return ResponseEntity.ok(booking);
    }
    
    @GetMapping("/number/{bookingNumber}")
    public ResponseEntity<TableBooking> getBookingByNumber(
            @PathVariable String bookingNumber,
            @AuthenticationPrincipal UserDetails userDetails) {
        
        Long userId = extractUserId(userDetails);
        TableBooking booking = bookingService.getBookingByNumber(bookingNumber, userId);
        return ResponseEntity.ok(booking);
    }
    
    @PutMapping("/{id}/cancel")
    public ResponseEntity<TableBooking> cancelBooking(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails userDetails) {
        
        Long userId = extractUserId(userDetails);
        TableBooking booking = bookingService.cancelBooking(id, userId);
        return ResponseEntity.ok(booking);
    }
    
    @GetMapping("/available-tables")
    public ResponseEntity<Map<String, Object>> getAvailableTables(
            @RequestParam Long locationId,
            @RequestParam String date,
            @RequestParam String time) {
        
        LocalDate bookingDate = LocalDate.parse(date);
        List<Integer> availableTables = bookingService.getAvailableTables(locationId, bookingDate, time);
        
        Map<String, Object> response = new HashMap<>();
        response.put("availableTables", availableTables);
        response.put("totalTables", 20);
        response.put("availableCount", availableTables.size());
        
        return ResponseEntity.ok(response);
    }
    
    // Admin endpoints
    @GetMapping("/admin/all")
    public ResponseEntity<List<TableBooking>> getAllBookings() {
        List<TableBooking> bookings = bookingService.getAllBookings();
        return ResponseEntity.ok(bookings);
    }
    
    @PutMapping("/admin/{id}/status")
    public ResponseEntity<TableBooking> updateBookingStatus(
            @PathVariable Long id,
            @RequestParam TableBooking.BookingStatus status) {
        
        TableBooking booking = bookingService.updateBookingStatus(id, status);
        return ResponseEntity.ok(booking);
    }
    
    @GetMapping("/admin/status/{status}")
    public ResponseEntity<List<TableBooking>> getBookingsByStatus(
            @PathVariable TableBooking.BookingStatus status) {
        
        List<TableBooking> bookings = bookingService.getBookingsByStatus(status);
        return ResponseEntity.ok(bookings);
    }
    
    private Long extractUserId(UserDetails userDetails) {
        // Assuming username is the email and you have a way to get userId
        // This is a simplified version - adjust based on your User implementation
        return ((org.codewithua.webapplicationmain.entity.User) userDetails).getId();
    }
}
