package com.hotel.bookingservice.dto;

import lombok.*;

import java.time.LocalDateTime;

@Data
public class RoomEvent {

    private String eventType;
    private Long roomId;
    private String bookingId;
    private String status;
    private LocalDateTime timestamp;
}