//package com.hotel.hotelservice.exception;
//
//import org.springframework.http.HttpStatus;
//import org.springframework.http.ResponseEntity;
//import org.springframework.web.bind.annotation.ExceptionHandler;
//import org.springframework.web.bind.annotation.RestControllerAdvice;
//
//import java.time.LocalDateTime;
//
//@RestControllerAdvice
//public class GlobalExceptionHandler {
//
//    @ExceptionHandler(HotelNotFoundException.class)
//    public ResponseEntity<ErrorResponse> handleHotelNotFound(HotelNotFoundException ex) {
//        return new ResponseEntity<>(
//                new ErrorResponse(404, ex.getMessage(), LocalDateTime.now().toString()),
//                HttpStatus.NOT_FOUND
//        );
//    }
//
//    @ExceptionHandler(Exception.class)
//    public ResponseEntity<ErrorResponse> handleGeneric(Exception ex) {
//        return new ResponseEntity<>(
//                new ErrorResponse(500, "Internal Server Error", LocalDateTime.now().toString()),
//                HttpStatus.INTERNAL_SERVER_ERROR
//        );
//    }
//}
