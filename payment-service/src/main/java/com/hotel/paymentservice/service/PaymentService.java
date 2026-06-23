package com.hotel.paymentservice.service;

import com.hotel.paymentservice.dto.PaymentResponse;
import com.hotel.paymentservice.entity.Payment;
import com.hotel.paymentservice.repository.PaymentRepository;
import feign.FeignException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
public class PaymentService {

    @Autowired
    private PaymentRepository repo;

    @Autowired
    private RoomClient roomClient;

    public PaymentResponse processPayment(Long roomId, Double amount, boolean successFlag) {

        // Generate unique bookingId for every request
        String bookingId = UUID.randomUUID().toString();

        String paymentStatus;
        String bookingStatus;

        try {
            // Step 1: Lock the room
            roomClient.lockRoom(roomId, bookingId);

        } catch (FeignException.Conflict ex) {

            System.out.println(" No rooms available for bookingId: " + bookingId);

            // Save failed payment also (important for audit)
            Payment failedPayment = new Payment();
            failedPayment.setRoomId(roomId);
            failedPayment.setAmount(amount);
            failedPayment.setBookingId(bookingId);
            failedPayment.setStatus("FAILED");
            failedPayment.setCreatedAt(LocalDateTime.now());

            repo.save(failedPayment);

            return new PaymentResponse(bookingId, "FAILED", "NO_ROOMS_AVAILABLE");
        }

        // Step 2: Decide payment status
        paymentStatus = successFlag ? "SUCCESS" : "FAILED";

        // Step 3: Save payment in DB
        Payment payment = new Payment();
        payment.setRoomId(roomId);
        payment.setAmount(amount);
        payment.setBookingId(bookingId);
        payment.setStatus(paymentStatus);
        payment.setCreatedAt(LocalDateTime.now());

        repo.save(payment);

        System.out.println("Payment saved for bookingId: " + bookingId);

        // Step 4: Confirm or Release room
        if (successFlag) {
            roomClient.confirmRoom(roomId, bookingId);
            bookingStatus = "CONFIRMED";

            System.out.println("Room confirmed for bookingId: " + bookingId);

        } else {
            roomClient.releaseRoom(roomId, bookingId);
            bookingStatus = "CANCELLED";

            System.out.println("⚠️ Payment failed → Room released for bookingId: " + bookingId);
        }

        // Step 5: Return response
        return new PaymentResponse(bookingId, paymentStatus, bookingStatus);
    }
}