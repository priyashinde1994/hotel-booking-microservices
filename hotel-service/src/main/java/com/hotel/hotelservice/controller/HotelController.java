package com.hotel.hotelservice.controller;

import com.hotel.hotelservice.entity.Hotel;
import com.hotel.hotelservice.service.HotelService;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/hotels")
@RequiredArgsConstructor
@Tag(name = "Hotel APIs")
public class HotelController {
    private final HotelService hotelService;

    @GetMapping("/test")
    public String test() {
        return "Hotel Service Working ";
    }

    //  Get all hotels
    @GetMapping
    public List<Hotel> getAllHotels() {
        return hotelService.getAllHotels();
    }

    //  Get hotel by ID
    @GetMapping("/{id}")
    public Hotel getHotel(@PathVariable String id) {
        return hotelService.getHotelById(id);
    }

    //  Create hotel
    @PostMapping
    public Hotel createHotel(@RequestBody Hotel hotel) {
        return hotelService.createHotel(hotel);
    }

    //  Update hotel
    @PutMapping("/{id}")
    public Hotel updateHotel(@PathVariable String id,
                             @RequestBody Hotel hotel) {
        return hotelService.updateHotel(id, hotel);
    }

    //  Delete hotel
    @DeleteMapping("/{id}")
    public String deleteHotel(@PathVariable String id) {
        hotelService.deleteHotel(id);
        return "Hotel deleted successfully";
    }

    //  Filter by city
    @GetMapping("/city/{city}")
    public List<Hotel> getByCity(@PathVariable String city) {
        return hotelService.getByCity(city);
    }

    //  Active hotels
    @GetMapping("/active")
    public List<Hotel> getActiveHotels() {
        return hotelService.getIsActiveHotels();
    }

    
}