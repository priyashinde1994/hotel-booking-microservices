package com.hotel.roomservice.dto;

import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import lombok.Data;

@Data
public class RoomRequestDTO{
    @Id
    @GeneratedValue
    private Long id;

    private Long hotelId;
    private String type;
    private int totalRooms;
    private int availableRooms;
    private String status;
}
