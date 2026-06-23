package com.hotel.roomservice.dto;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class RoomEvent {

    private String eventType;
    private Long roomId;
    private String status;
    private String bookingId;
    private LocalDateTime timestamp;

}
