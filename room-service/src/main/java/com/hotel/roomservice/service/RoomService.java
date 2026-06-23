package com.hotel.roomservice.service;

import com.hotel.roomservice.dto.RoomRequestDTO;
import com.hotel.roomservice.entity.Room;
import com.hotel.roomservice.dto.RoomEvent;
import com.hotel.roomservice.entity.RoomStatus;
import com.hotel.roomservice.exception.NoRoomAvailableException;
import com.hotel.roomservice.exception.RoomNotFoundException;
import com.hotel.roomservice.kafka.KafkaProducerService;
import com.hotel.roomservice.repository.RoomRepository;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class RoomService {
    @Autowired
    private KafkaProducerService kafkaProducer;

    @Autowired
    private RoomRepository repo;

    @Autowired
    private StringRedisTemplate redisTemplate;

    @Autowired
    private HotelClient hotelClient;

    private static final String LOCK_PREFIX = "room:";

    /* CREATE ROOM */
    public Room createRoom(RoomRequestDTO dto) {

        validateHotel(dto.getHotelId());

        Room room = new Room();
        room.setHotelId(dto.getHotelId());
        room.setType(dto.getType());
        room.setTotalRooms(dto.getTotalRooms());
        room.setAvailableRooms(dto.getAvailableRooms());
        room.setStatus(RoomStatus.AVAILABLE);

        return repo.save(room);
    }

    /* AVAILABLE ROOMS */
    public List<Room> getAvailableRooms(Long hotelId) {
        return repo.findByHotelIdAndAvailableRoomsGreaterThan(hotelId, 0);
    }

    public boolean lockRoom(Long roomId, String bookingId) {

        String counterKey = "room:" + roomId;
        String bookingKey = "room:" + roomId + ":booking:" + bookingId;

        Room room = repo.findById(roomId).orElseThrow();

        // prevent duplicate lock
        Boolean alreadyLocked = redisTemplate.hasKey(bookingKey);
        if (Boolean.TRUE.equals(alreadyLocked)) {
            return true;
        }

        // increment lock count
        Long currentLocks = redisTemplate.opsForValue().increment(counterKey);

        if (currentLocks > room.getAvailableRooms()) {
            //  rollback increment
            redisTemplate.opsForValue().decrement(counterKey);
            throw new NoRoomAvailableException("No rooms available to lock");

        }

        // store booking lock
        redisTemplate.opsForValue().set(bookingKey, "LOCKED", Duration.ofMinutes(10));

        room.setStatus(RoomStatus.LOCKED);
        repo.save(room);

        publishEvent("ROOM_LOCKED", roomId, bookingId, RoomStatus.LOCKED);

        return true;
    }

    public void releaseRoom(Long roomId, String bookingId) {

        String counterKey = "room:" + roomId;
        String bookingKey = "room:" + roomId + ":booking:" + bookingId;

        System.out.println("👉 RELEASE called for " + bookingId);

        Boolean exists = redisTemplate.hasKey(bookingKey);

        if (!Boolean.TRUE.equals(exists)) {
            System.out.println("⚠️ No lock found → skipping release");
            return; // idempotent
        }

        redisTemplate.delete(bookingKey);
        redisTemplate.opsForValue().decrement(counterKey);

        Room room = repo.findById(roomId).orElseThrow();
        room.setStatus(RoomStatus.AVAILABLE);
        repo.save(room);

        publishEvent("ROOM_RELEASED", roomId, bookingId, RoomStatus.AVAILABLE);
        System.out.println("Booking cancelled");
    }
    @Transactional
    public void confirmRoom(Long roomId, String bookingId) {

        String counterKey = "room:" + roomId;
        String bookingKey = "room:" + roomId + ":booking:" + bookingId;

        Boolean exists = redisTemplate.hasKey(bookingKey);

        if (!Boolean.TRUE.equals(exists)) {
            throw new RuntimeException("Cannot confirm without valid lock");
        }

        Room room = repo.findById(roomId)
                .orElseThrow(() -> new RoomNotFoundException("Room not found: " + roomId));

        if (room.getAvailableRooms() <= 0) {
            throw new NoRoomAvailableException("No rooms available to lock");
        }

        room.setAvailableRooms(room.getAvailableRooms() - 1);

        if (room.getAvailableRooms() == 0) {
            room.setStatus(RoomStatus.FULL);
        } else {
            room.setStatus(RoomStatus.AVAILABLE);
        }

        repo.save(room);

        // CLEAN LOCK
        redisTemplate.delete(bookingKey);
        redisTemplate.opsForValue().decrement(counterKey);

        // PUBLISH EVENT
        publishEvent("ROOM_CONFIRMED", roomId, bookingId, room.getStatus());

        System.out.println("ROOM_CONFIRMED published for " + bookingId);
    }

    /* GET ROOM */
    public Room getRoom(Long roomId) {
        return repo.findById(roomId).orElseThrow();
    }

    private void publishEvent(String eventType, Long roomId, String bookingId, RoomStatus status) {

        RoomEvent event = new RoomEvent();
        event.setEventType(eventType);
        event.setRoomId(roomId);
        event.setBookingId(bookingId);
        event.setStatus(status.name());
        event.setTimestamp(LocalDateTime.now());

        kafkaProducer.sendEvent(event);
    }

    /* HOTEL VALIDATION */
    private void validateHotel(Long hotelId) {
        try {
            hotelClient.getHotel(String.valueOf(hotelId));
        } catch (Exception ex) {
            throw new RuntimeException("Invalid hotel ID");
        }
    }
}
