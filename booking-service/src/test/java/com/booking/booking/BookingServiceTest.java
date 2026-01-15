package com.booking.booking;

import com.booking.booking.dto.BookingDTO;
import com.booking.booking.dto.CreateBookingRequest;
import com.booking.booking.entity.User;
import com.booking.booking.repository.UserRepository;
import com.booking.booking.service.BookingService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import com.booking.booking.client.HotelClient;
import com.booking.booking.dto.RoomDTO;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@SpringBootTest
class BookingServiceTest {

    @Autowired
    private BookingService bookingService;

    @Autowired
    private UserRepository userRepository;

    @MockBean
    private HotelClient hotelClient;

    private User testUser;

    @BeforeEach
    void setUp() {
        testUser = userRepository.findByUsername("user")
                .orElseGet(() -> {
                    User u = new User();
                    u.setUsername("user");
                    u.setPassword("password");
                    u.setRole("USER");
                    return userRepository.save(u);
                });
    }

    @Test
    void testCreateBookingSuccess() {
        RoomDTO room = new RoomDTO(1L, 1L, "101", true, 0);
        when(hotelClient.getRecommendedRooms()).thenReturn(List.of(room));
        doNothing().when(hotelClient).confirmAvailability(any(), any());

        CreateBookingRequest request = new CreateBookingRequest(
                null, LocalDate.now().plusDays(1), LocalDate.now().plusDays(3), true
        );

        BookingDTO booking = bookingService.createBooking("user", request);

        assertNotNull(booking);
        assertEquals("CONFIRMED", booking.getStatus());
        assertEquals("user", booking.getUsername());
        verify(hotelClient, times(1)).confirmAvailability(any(), any());
    }

    @Test
    void testGetUserBookings() {
        List<BookingDTO> bookings = bookingService.getUserBookings("user");
        assertNotNull(bookings);
    }

    @Test
    void testCreateBookingInvalidDates() {
        CreateBookingRequest request = new CreateBookingRequest(
                1L, LocalDate.now().plusDays(3), LocalDate.now().plusDays(1), false
        );

        assertThrows(RuntimeException.class, () -> {
            bookingService.createBooking("user", request);
        });
    }
}


