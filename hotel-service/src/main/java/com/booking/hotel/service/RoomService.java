package com.booking.hotel.service;

import com.booking.hotel.dto.ConfirmAvailabilityRequest;
import com.booking.hotel.dto.RoomDTO;
import com.booking.hotel.entity.Hotel;
import com.booking.hotel.entity.Room;
import com.booking.hotel.repository.HotelRepository;
import com.booking.hotel.repository.RoomRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class RoomService {
    private final RoomRepository roomRepository;
    private final HotelRepository hotelRepository;
    private final Map<String, Boolean> processedRequests = new ConcurrentHashMap<>();

    @Transactional(readOnly = true)
    public List<RoomDTO> getAvailableRooms() {
        return roomRepository.findByAvailableTrue().stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<RoomDTO> getRecommendedRooms() {
        return roomRepository.findAvailableRoomsRecommended().stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    @Transactional
    public RoomDTO createRoom(RoomDTO roomDTO) {
        Hotel hotel = hotelRepository.findById(roomDTO.getHotelId())
                .orElseThrow(() -> new RuntimeException("Hotel not found"));

        Room room = new Room();
        room.setHotel(hotel);
        room.setNumber(roomDTO.getNumber());
        room.setAvailable(true);
        room.setTimesBooked(0);

        Room saved = roomRepository.save(room);
        log.info("Created room: {} in hotel: {}", saved.getNumber(), hotel.getName());
        return toDTO(saved);
    }

    @Transactional
    public void confirmAvailability(Long roomId, ConfirmAvailabilityRequest request) {
        if (processedRequests.containsKey(request.getRequestId())) {
            log.info("Request {} already processed (idempotency)", request.getRequestId());
            return;
        }

        Room room = roomRepository.findById(roomId)
                .orElseThrow(() -> new RuntimeException("Room not found"));

        if (!room.getAvailable()) {
            throw new RuntimeException("Room is not available");
        }

        room.setTimesBooked(room.getTimesBooked() + 1);
        roomRepository.save(room);
        
        processedRequests.put(request.getRequestId(), true);
        log.info("Confirmed availability for room {} (requestId: {})", roomId, request.getRequestId());
    }

    @Transactional
    public void releaseRoom(Long roomId, String requestId) {
        if (!processedRequests.containsKey(requestId)) {
            log.info("Request {} not found, nothing to release", requestId);
            return;
        }

        Room room = roomRepository.findById(roomId)
                .orElseThrow(() -> new RuntimeException("Room not found"));

        if (room.getTimesBooked() > 0) {
            room.setTimesBooked(room.getTimesBooked() - 1);
            roomRepository.save(room);
        }

        processedRequests.remove(requestId);
        log.info("Released room {} (requestId: {})", roomId, requestId);
    }

    private RoomDTO toDTO(Room room) {
        return new RoomDTO(
                room.getId(),
                room.getHotel().getId(),
                room.getNumber(),
                room.getAvailable(),
                room.getTimesBooked()
        );
    }
}


