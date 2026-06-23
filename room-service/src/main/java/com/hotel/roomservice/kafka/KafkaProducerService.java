package com.hotel.roomservice.kafka;

import com.hotel.roomservice.dto.RoomEvent;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
public class KafkaProducerService {

    private static final String TOPIC = "room-events";

    @Autowired
    private KafkaTemplate<String, RoomEvent> kafkatmp;

    public void sendEvent(RoomEvent event) {
        kafkatmp.send(TOPIC, String.valueOf(event.getRoomId()), event);
    }
}
