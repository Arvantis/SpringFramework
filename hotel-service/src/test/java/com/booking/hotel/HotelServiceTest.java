package com.booking.hotel;

import com.booking.hotel.dto.HotelDTO;
import com.booking.hotel.dto.RoomDTO;
import com.booking.hotel.service.HotelService;
import com.booking.hotel.service.RoomService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class HotelServiceTest {

    @Autowired
    private HotelService hotelService;

    @Autowired
    private RoomService roomService;

    @Test
    void testGetAllHotels() {
        List<HotelDTO> hotels = hotelService.getAllHotels();
        assertNotNull(hotels);
        assertTrue(hotels.size() >= 3);
    }

    @Test
    void testGetRecommendedRooms() {
        List<RoomDTO> rooms = roomService.getRecommendedRooms();
        assertNotNull(rooms);
        assertTrue(rooms.size() > 0);
        
        for (int i = 0; i < rooms.size() - 1; i++) {
            RoomDTO current = rooms.get(i);
            RoomDTO next = rooms.get(i + 1);
            assertTrue(current.getTimesBooked() <= next.getTimesBooked());
        }
    }

    @Test
    void testCreateHotel() {
        HotelDTO newHotel = new HotelDTO(null, "Test Hotel", "Test Address");
        HotelDTO created = hotelService.createHotel(newHotel);
        
        assertNotNull(created.getId());
        assertEquals("Test Hotel", created.getName());
        assertEquals("Test Address", created.getAddress());
    }
}


