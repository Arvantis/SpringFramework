package com.booking.hotel;

import com.booking.hotel.dto.HotelDTO;
import com.booking.hotel.service.JwtService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class HotelControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private JwtService jwtService;

    @Test
    void testGetHotels() throws Exception {
        String token = jwtService.generateToken("testuser", "USER");
        
        mockMvc.perform(get("/api/hotels")
                .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());
    }

    @Test
    void testCreateHotelUnauthorized() throws Exception {
        HotelDTO hotelDTO = new HotelDTO(null, "New Hotel", "New Address");
        String token = jwtService.generateToken("testuser", "USER");

        mockMvc.perform(post("/api/hotels")
                .header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(hotelDTO)))
                .andExpect(status().isForbidden());
    }

    @Test
    void testCreateHotelAsAdmin() throws Exception {
        HotelDTO hotelDTO = new HotelDTO(null, "Admin Hotel", "Admin Address");
        String token = jwtService.generateToken("admin", "ADMIN");

        mockMvc.perform(post("/api/hotels")
                .header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(hotelDTO)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("Admin Hotel"));
    }
}


