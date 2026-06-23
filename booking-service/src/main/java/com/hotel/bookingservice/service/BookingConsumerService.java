package com.hotel.bookingservice.service;

import com.hotel.bookingservice.dto.RoomEvent;
import com.hotel.bookingservice.entity.Booking;
import com.hotel.bookingservice.exception.InvalidBookingStateException;
import com.hotel.bookingservice.repository.BookingRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class BookingConsumerService {

    @Autowired
    private BookingRepository bookingRepo;

    @KafkaListener(topics = "room-events", groupId = "booking-group")
    public void consume(RoomEvent event) {

        System.out.println("\n EVENT RECEIVED: " + event.getEventType() +
                " | BookingId: " + event.getBookingId());

        switch (event.getEventType()) {

            case "ROOM_LOCKED":
                handleRoomLocked(event);
                break;

            case "ROOM_CONFIRMED":
                handleRoomConfirmed(event);
                break;

            case "ROOM_RELEASED":
                handleRoomReleased(event);
                break;
        }
    }

    // CREATE OR UPDATE LOCK
    private void handleRoomLocked(RoomEvent event) {

        Booking booking = bookingRepo
                .findByBookingId(event.getBookingId())
                .orElse(null);

        if (booking == null) {
            booking = Booking.builder()
                    .bookingId(event.getBookingId())
                    .roomId(event.getRoomId())
                    .status("LOCKED")
                    .createdAt(LocalDateTime.now())
                    .build();

            bookingRepo.save(booking);

            System.out.println("Booking CREATED (LOCKED): " + event.getBookingId());
        } else {
            // HANDLE RETRY / CANCELLED CASE
            booking.setStatus("LOCKED");
            booking.setRoomId(event.getRoomId());
            bookingRepo.save(booking);

            System.out.println("Booking UPDATED to LOCKED: " + event.getBookingId());
        }
    }

    // CONFIRM
    private void handleRoomConfirmed(RoomEvent event) {

        bookingRepo.findByBookingId(event.getBookingId())
                .ifPresent(booking -> {

                    System.out.println("Current Status: " + booking.getStatus());

                    // IDEMPOTENT
                    if ("CONFIRMED".equals(booking.getStatus())) {
                        System.out.println("⚠️ Already CONFIRMED → skipping");
                        return;
                    }

                    if (!"LOCKED".equals(booking.getStatus())) {
                        System.out.println("⚠️ Invalid state for CONFIRM: " + booking.getStatus());
                        return;
                    }

                    booking.setStatus("CONFIRMED");
                    bookingRepo.save(booking);

                    System.out.println("Booking CONFIRMED: " + event.getBookingId());
                });
    }

    // CANCEL (STRICT)
    private void handleRoomReleased(RoomEvent event) {

        bookingRepo.findByBookingId(event.getBookingId())
                .ifPresent(booking -> {

                    System.out.println("Current Status: " + booking.getStatus());

                    // ONLY CANCEL IF LOCKED
                    if (!"LOCKED".equals(booking.getStatus())) {
                        throw new InvalidBookingStateException(
                                "Cannot cancel booking. Current state: " + booking.getStatus()
                        );
                    }

                    booking.setStatus("CANCELLED");
                    bookingRepo.save(booking);

                    System.out.println(" Booking CANCELLED: " + event.getBookingId());
                });
    }
}
