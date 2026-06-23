package com.hotel.hotelservice.repository;

import com.hotel.hotelservice.entity.Hotel;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface HotelRepository extends JpaRepository<Hotel,String> {

    List<Hotel> findByCity(String city);

    List<Hotel> findByIsActive(boolean isActive);
}
