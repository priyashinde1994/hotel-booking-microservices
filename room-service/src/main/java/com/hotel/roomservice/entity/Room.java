package com.hotel.roomservice.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "room")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Room {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long hotelId;

    private String type;

    private int totalRooms;

    private int availableRooms;

    @Enumerated(EnumType.STRING)
    private RoomStatus status;

    @Version   // ADD THIS
    private Integer version;
}

