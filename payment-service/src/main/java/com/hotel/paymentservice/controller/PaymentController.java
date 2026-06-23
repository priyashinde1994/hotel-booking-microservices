package com.hotel.paymentservice.controller;

import com.hotel.paymentservice.dto.PaymentResponse;
import com.hotel.paymentservice.service.PaymentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
@RestController
@RequestMapping("/payment")
public class PaymentController {

    @Autowired
    private PaymentService service;@PostMapping("/pay")
    public ResponseEntity<PaymentResponse> pay(
            @RequestParam Long roomId,
            @RequestParam Double amount,
            @RequestParam(defaultValue = "true") boolean successFlag
    ) {

        PaymentResponse response = service.processPayment(roomId, amount, successFlag);

        // Business failure (no rooms)
        if ("NO_ROOMS_AVAILABLE".equals(response.getBookingStatus())) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(response);
        }

        // Payment failed
        if ("FAILED".equals(response.getPaymentStatus())) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
        }

        // Success
        return ResponseEntity.ok(response);
    }

    @GetMapping("/test")
    public String test() {
        return "Payment Service Working";
    }
}
