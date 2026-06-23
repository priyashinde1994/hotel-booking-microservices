package com.hotel.hotelservice.service;

import com.hotel.hotelservice.entity.Hotel;
import com.hotel.hotelservice.exception.HotelNotFoundException;
import com.hotel.hotelservice.repository.HotelRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.List;

@RequiredArgsConstructor
@Service
public class HotelService {
    private final HotelRepository hotelRepository;
    private final RedisTemplate<String, Object> redisTemplate;
    private static final String HOTEL_CACHE_KEY = "HOTELS";


    // Get all hotels (cache)
    public List<Hotel> getAllHotels() {

        List<Hotel> cached =
                (List<Hotel>) redisTemplate.opsForValue().get(HOTEL_CACHE_KEY);

        if (cached != null) {
            System.out.println("From Redis Cache");
            return cached;
        }

        List<Hotel> hotels = hotelRepository.findAll();

        redisTemplate.opsForValue().set(HOTEL_CACHE_KEY, hotels);

        return hotels;
    }


    //  Get by ID
    public Hotel getHotelById(String id) {
        return hotelRepository.findById(id)
                .orElseThrow(() -> new HotelNotFoundException("Hotel not found: " + id));
    }

    //  Create
    public Hotel createHotel(Hotel hotel) {
        Hotel saved = hotelRepository.save(hotel);

        redisTemplate.delete(HOTEL_CACHE_KEY);

        return saved;
    }

    //  Update
    public Hotel updateHotel(String id, Hotel request) {

        Hotel hotel = hotelRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Hotel not found"));

        hotel.setName(request.getName());
        hotel.setCity(request.getCity());
        hotel.setAddress(request.getAddress());
        hotel.setCountry(request.getCountry());
        hotel.setDescription(request.getDescription());
        hotel.setRating(request.getRating());
        hotel.setEmail(request.getEmail());
        hotel.setPhoneNumber(request.getPhoneNumber());
        hotel.setImageUrl(request.getImageUrl());
        hotel.setActive(request.isActive());

        redisTemplate.delete(HOTEL_CACHE_KEY);

        return hotelRepository.save(hotel);
    }

    //  Delete (soft delete better)
    public void deleteHotel(String id) {
        hotelRepository.deleteById(id);
        redisTemplate.delete(HOTEL_CACHE_KEY);
    }

    //  Filter by city
    public List<Hotel> getByCity(String city) {
        return hotelRepository.findByCity(city);
    }

    //  Active hotels only
    public List<Hotel> getIsActiveHotels() {
        return hotelRepository.findByIsActive(true);
    }


}
