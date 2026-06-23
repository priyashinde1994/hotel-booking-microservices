package com.hotel.roomservice.controller;

import com.hotel.roomservice.dto.RoomRequestDTO;
import com.hotel.roomservice.entity.Room;
import com.hotel.roomservice.service.RoomService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/rooms")
public class RoomController {

    @Autowired
    private RoomService service;

    @GetMapping("/test")
    public String test() {
        return "Room Service Working";
    }

    /* CREATE ROOM */
    @PostMapping
    public Room create(@RequestBody RoomRequestDTO dto) {
        return service.createRoom(dto);
    }

    /* AVAILABLE ROOMS */
    @GetMapping("/available/{hotelId}")
    public List<Room> available(@PathVariable Long hotelId) {
        return service.getAvailableRooms(hotelId);
    }

    /* LOCK ROOM */
    @PostMapping(value = "/lock/{roomId}", produces = "application/json")
    public ResponseEntity<Boolean> lock(@PathVariable Long roomId,
                                        @RequestParam String bookingId) {

        boolean success = service.lockRoom(roomId, bookingId);
        return ResponseEntity.ok(success);
    }

    /* RELEASE ROOM */@PostMapping(value = "/release/{roomId}", produces = "application/json")
    public ResponseEntity<Void> release(@PathVariable Long roomId,
                                        @RequestParam String bookingId) {

        service.releaseRoom(roomId, bookingId);
        return ResponseEntity.ok().build();
    }
    /* CONFIRM BOOKING */
    @PostMapping(value = "/confirm/{roomId}", produces = "application/json")
    public ResponseEntity<Void> confirm(@PathVariable Long roomId,
                                        @RequestParam String bookingId) {

        service.confirmRoom(roomId, bookingId);
        return ResponseEntity.ok().build();
    }

    /* GET ROOM */
    @GetMapping("/{roomId}")
    public Room get(@PathVariable Long roomId) {
        return service.getRoom(roomId);
    }
}
