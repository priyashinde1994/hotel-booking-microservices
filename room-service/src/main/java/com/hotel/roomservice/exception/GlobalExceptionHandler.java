//package com.hotel.roomservice.exception;
//
//import org.springframework.http.HttpStatus;
//import org.springframework.http.ResponseEntity;
//
//import org.springframework.web.bind.annotation.ExceptionHandler;
//import org.springframework.web.bind.annotation.RestControllerAdvice;
//
//import java.time.LocalDateTime;
//
//@RestControllerAdvice
//public class GlobalExceptionHandler {
//
//    @ExceptionHandler(NoRoomAvailableException.class)
//    public ResponseEntity<ErrorResponse> handleNoRoom(NoRoomAvailableException ex) {
//        return new ResponseEntity<>(
//                new ErrorResponse(409, ex.getMessage(), LocalDateTime.now().toString()),
//                HttpStatus.CONFLICT
//        );
//    }
//
//    @ExceptionHandler(RoomNotFoundException.class)
//    public ResponseEntity<ErrorResponse> handleRoomNotFound(RoomNotFoundException ex) {
//        return new ResponseEntity<>(
//                new ErrorResponse(404, ex.getMessage(), LocalDateTime.now().toString()),
//                HttpStatus.NOT_FOUND
//        );
//    }
//
//
//}