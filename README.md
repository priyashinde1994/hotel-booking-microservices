# 🏨 Hotel Booking Microservices Project

This is a distributed **Hotel Booking System** built using **Spring Boot Microservices Architecture** with Redis, Kafka, and Saga Pattern to handle scalability, fault tolerance, and concurrency.

---

## 🚀 Architecture Diagram

```
                         API Gateway
                              │
        ┌─────────────────────┼─────────────────────┐
        │                     │                     │
   Booking Service     Payment Service      Hotel Service
                            │                     │
                            ▼                     ▼
                      Room Service          Redis Cache
                            │
                            ▼
                       Redis (Locking)

                        Kafka
           (ROOM_LOCKED / CONFIRMED / RELEASED)

        booking_db   payment_db   room_db   hotel_db
```

---

## 🧠 Overview

This system follows a **microservices-based architecture** where each service is independent and has its own database. Communication is done via REST (Feign Client) and asynchronous messaging using Kafka.

---

## 🛠️ Tech Stack

- Java, Spring Boot
- Spring Cloud (Eureka, Gateway)
- PostgreSQL
- Redis (Caching + Distributed Locking)
- Apache Kafka
- Feign Client
- Maven

---

## 📦 Services

### 🏨 Hotel Service
- Manages hotel data
- Uses Redis cache for faster access

---

### 🛏️ Room Service
- Manages room availability
- Handles Lock, Confirm, Release
- Uses Redis Distributed Locking to prevent overbooking
- Publishes Kafka events

---

### 💳 Payment Service
- Processes payment using flag-based approach (`successFlag`)
- Calls Room Service via Feign
- Implements Saga Pattern (Choreography)
- Saves payment records

---

### 📦 Booking Service
- Consumes Kafka events
- Updates booking status

---

### 🌐 API Gateway
- Routes requests to services

---

### 🔍 Eureka Server
- Service discovery

---

## 🔁 Flow

1. Payment request comes with `roomId`
2. Payment service generates `bookingId`
3. Room is locked
4. If payment success → room confirmed
5. If payment failed → room released
6. Kafka publishes events
7. Booking service updates status

---

## 🔐 Concurrency Handling

- Redis-based distributed locking
- Prevents multiple users from booking same room

---

## 📊 Databases

- hotel_db
- room_db
- payment_db
- booking_db

Each service uses its own database.

---

## ▶️ How to Run

1. Start Eureka Server
2. Start all services:
   - Hotel
   - Room
   - Payment
   - Booking
   - API Gateway
3. Start Redis & Kafka
4. Use Postman to test

---

## 📌 Sample API

```
POST /payment/pay?roomId=1&amount=1000&successFlag=true
```

---

## 💡 Summary

This project demonstrates a real-world microservices system using Redis for concurrency handling and Kafka-based Saga pattern for distributed transactions.

---

## 👨‍💻 Author

Priyanka Shinde

