package com.booking.booking.client;

import com.booking.booking.config.FeignConfig;
import com.booking.booking.dto.RoomDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@FeignClient(name = "hotel-service", configuration = FeignConfig.class)
public interface HotelClient {
    
    @GetMapping("/api/rooms/recommend")
    List<RoomDTO> getRecommendedRooms();
    
    @PostMapping("/api/rooms/{id}/confirm-availability")
    void confirmAvailability(@PathVariable("id") Long roomId, @RequestBody ConfirmAvailabilityRequest request);
    
    @PostMapping("/api/rooms/{id}/release")
    void releaseRoom(@PathVariable("id") Long roomId, @RequestParam("requestId") String requestId);
}


