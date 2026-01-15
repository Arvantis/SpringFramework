package com.booking.booking.controller;

import com.booking.booking.dto.BookingDTO;
import com.booking.booking.dto.CreateBookingRequest;
import com.booking.booking.service.BookingService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
public class BookingController {
    private final BookingService bookingService;

    @PostMapping("/booking")
    @ResponseStatus(HttpStatus.CREATED)
    public BookingDTO createBooking(@RequestBody CreateBookingRequest request, Authentication authentication) {
        return bookingService.createBooking(authentication.getName(), request);
    }

    @GetMapping("/bookings")
    public List<BookingDTO> getUserBookings(Authentication authentication) {
        return bookingService.getUserBookings(authentication.getName());
    }

    @GetMapping("/booking/{id}")
    public BookingDTO getBooking(@PathVariable Long id, Authentication authentication) {
        return bookingService.getBooking(id, authentication.getName());
    }

    @DeleteMapping("/booking/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void cancelBooking(@PathVariable Long id, Authentication authentication) {
        bookingService.cancelBooking(id, authentication.getName());
    }
}


