package com.booking.hotel.controller;

import com.booking.hotel.dto.ConfirmAvailabilityRequest;
import com.booking.hotel.dto.RoomDTO;
import com.booking.hotel.service.RoomService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/rooms")
@RequiredArgsConstructor
public class RoomController {
    private final RoomService roomService;

    @GetMapping
    public List<RoomDTO> getAvailableRooms() {
        return roomService.getAvailableRooms();
    }

    @GetMapping("/recommend")
    public List<RoomDTO> getRecommendedRooms() {
        return roomService.getRecommendedRooms();
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @ResponseStatus(HttpStatus.CREATED)
    public RoomDTO createRoom(@RequestBody RoomDTO roomDTO) {
        return roomService.createRoom(roomDTO);
    }

    @PostMapping("/{id}/confirm-availability")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void confirmAvailability(@PathVariable Long id, @RequestBody ConfirmAvailabilityRequest request) {
        roomService.confirmAvailability(id, request);
    }

    @PostMapping("/{id}/release")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void releaseRoom(@PathVariable Long id, @RequestParam String requestId) {
        roomService.releaseRoom(id, requestId);
    }
}


