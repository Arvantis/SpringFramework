package com.booking.hotel.config;

import com.booking.hotel.entity.Hotel;
import com.booking.hotel.entity.Room;
import com.booking.hotel.repository.HotelRepository;
import com.booking.hotel.repository.RoomRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class DataInitializer implements CommandLineRunner {
    private final HotelRepository hotelRepository;
    private final RoomRepository roomRepository;

    @Override
    public void run(String... args) {
        Hotel hotel1 = new Hotel();
        hotel1.setName("Grand Hotel");
        hotel1.setAddress("123 Main St, Moscow");
        hotelRepository.save(hotel1);

        Hotel hotel2 = new Hotel();
        hotel2.setName("City Inn");
        hotel2.setAddress("456 Park Ave, Moscow");
        hotelRepository.save(hotel2);

        Hotel hotel3 = new Hotel();
        hotel3.setName("Resort Paradise");
        hotel3.setAddress("789 Beach Rd, Sochi");
        hotelRepository.save(hotel3);

        for (int i = 1; i <= 5; i++) {
            Room room = new Room();
            room.setHotel(hotel1);
            room.setNumber("10" + i);
            room.setAvailable(true);
            room.setTimesBooked(0);
            roomRepository.save(room);
        }

        for (int i = 1; i <= 5; i++) {
            Room room = new Room();
            room.setHotel(hotel2);
            room.setNumber("20" + i);
            room.setAvailable(true);
            room.setTimesBooked(0);
            roomRepository.save(room);
        }

        for (int i = 1; i <= 5; i++) {
            Room room = new Room();
            room.setHotel(hotel3);
            room.setNumber("30" + i);
            room.setAvailable(true);
            room.setTimesBooked(0);
            roomRepository.save(room);
        }

        log.info("Data initialized: 3 hotels and 15 rooms");
    }
}


