package com.booking.booking.service;

import com.booking.booking.client.ConfirmAvailabilityRequest;
import com.booking.booking.client.HotelClient;
import com.booking.booking.dto.BookingDTO;
import com.booking.booking.dto.CreateBookingRequest;
import com.booking.booking.dto.RoomDTO;
import com.booking.booking.entity.Booking;
import com.booking.booking.entity.BookingStatus;
import com.booking.booking.entity.User;
import com.booking.booking.repository.BookingRepository;
import com.booking.booking.repository.UserRepository;
import feign.FeignException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.retry.annotation.Backoff;
import org.springframework.retry.annotation.Retryable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class BookingService {
    private final BookingRepository bookingRepository;
    private final UserRepository userRepository;
    private final HotelClient hotelClient;

    @Transactional
    public BookingDTO createBooking(String username, CreateBookingRequest request) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (request.getStartDate().isAfter(request.getEndDate())) {
            throw new RuntimeException("Start date must be before end date");
        }

        String requestId = UUID.randomUUID().toString();
        
        Long roomId = request.getRoomId();
        if (Boolean.TRUE.equals(request.getAutoSelect())) {
            roomId = selectRoomAutomatically();
        }

        if (roomId == null) {
            throw new RuntimeException("No available rooms");
        }

        Booking booking = new Booking();
        booking.setUser(user);
        booking.setRoomId(roomId);
        booking.setStartDate(request.getStartDate());
        booking.setEndDate(request.getEndDate());
        booking.setStatus(BookingStatus.PENDING);
        booking.setCreatedAt(LocalDateTime.now());
        booking.setRequestId(requestId);

        Booking saved = bookingRepository.save(booking);
        log.info("Booking created with status PENDING: bookingId={}, requestId={}", saved.getId(), requestId);

        try {
            confirmWithHotelService(saved);
            saved.setStatus(BookingStatus.CONFIRMED);
            bookingRepository.save(saved);
            log.info("Booking confirmed: bookingId={}", saved.getId());
        } catch (Exception e) {
            log.error("Failed to confirm booking: bookingId={}, error={}", saved.getId(), e.getMessage());
            saved.setStatus(BookingStatus.CANCELLED);
            bookingRepository.save(saved);
            compensate(saved);
            throw new RuntimeException("Booking failed: " + e.getMessage());
        }

        return toDTO(saved);
    }

    @Retryable(
            retryFor = {FeignException.class, Exception.class},
            maxAttempts = 3,
            backoff = @Backoff(delay = 500, multiplier = 2)
    )
    public void confirmWithHotelService(Booking booking) {
        log.info("Attempting to confirm availability with Hotel Service: bookingId={}, attempt", booking.getId());
        
        ConfirmAvailabilityRequest request = new ConfirmAvailabilityRequest(
                booking.getRequestId(),
                booking.getStartDate(),
                booking.getEndDate()
        );
        
        hotelClient.confirmAvailability(booking.getRoomId(), request);
    }

    private void compensate(Booking booking) {
        try {
            log.info("Executing compensation: bookingId={}, requestId={}", booking.getId(), booking.getRequestId());
            hotelClient.releaseRoom(booking.getRoomId(), booking.getRequestId());
            log.info("Compensation successful: bookingId={}", booking.getId());
        } catch (Exception e) {
            log.error("Compensation failed: bookingId={}, error={}", booking.getId(), e.getMessage());
        }
    }

    private Long selectRoomAutomatically() {
        List<RoomDTO> rooms = hotelClient.getRecommendedRooms();
        if (rooms.isEmpty()) {
            return null;
        }
        return rooms.get(0).getId();
    }

    @Transactional(readOnly = true)
    public List<BookingDTO> getUserBookings(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        return bookingRepository.findByUserOrderByCreatedAtDesc(user).stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public BookingDTO getBooking(Long id, String username) {
        Booking booking = bookingRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Booking not found"));
        
        if (!booking.getUser().getUsername().equals(username)) {
            throw new RuntimeException("Access denied");
        }
        
        return toDTO(booking);
    }

    @Transactional
    public void cancelBooking(Long id, String username) {
        Booking booking = bookingRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Booking not found"));
        
        if (!booking.getUser().getUsername().equals(username)) {
            throw new RuntimeException("Access denied");
        }

        if (booking.getStatus() != BookingStatus.CONFIRMED) {
            throw new RuntimeException("Only confirmed bookings can be cancelled");
        }

        booking.setStatus(BookingStatus.CANCELLED);
        bookingRepository.save(booking);
        
        compensate(booking);
        log.info("Booking cancelled: bookingId={}", id);
    }

    private BookingDTO toDTO(Booking booking) {
        return new BookingDTO(
                booking.getId(),
                booking.getUser().getId(),
                booking.getUser().getUsername(),
                booking.getRoomId(),
                booking.getStartDate(),
                booking.getEndDate(),
                booking.getStatus().name(),
                booking.getCreatedAt()
        );
    }
}


