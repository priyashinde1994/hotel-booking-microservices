package com.hotel.bookingservice.controller;

import com.hotel.bookingservice.entity.Booking;
import com.hotel.bookingservice.exception.BookingNotFoundException;
import com.hotel.bookingservice.repository.BookingRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/booking")
public class BookingController {

    @Autowired
    private BookingRepository bookingRepo;

    @GetMapping("/test")
    public String test() {
        return "Booking Service Working";
    }

    // Correct endpoint
    @GetMapping("/{id}")
    public Booking getBooking(@PathVariable String id) {

        return bookingRepo.findByBookingId(id)
                .orElseThrow(() ->
                        new BookingNotFoundException("Booking not found: " + id));
    }
}