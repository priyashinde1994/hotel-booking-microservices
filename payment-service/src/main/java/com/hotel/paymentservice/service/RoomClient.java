package com.hotel.paymentservice.service;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(name = "room-service")
public interface RoomClient {

    @PostMapping("/rooms/confirm/{roomId}")
    void confirmRoom(@PathVariable Long roomId,
                     @RequestParam String bookingId);

    @PostMapping("/rooms/release/{roomId}")
    void releaseRoom(@PathVariable Long roomId,
                     @RequestParam String bookingId);

    @PostMapping("/rooms/lock/{roomId}")
    boolean lockRoom(@PathVariable Long roomId,
                     @RequestParam String bookingId);


}
