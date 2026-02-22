# 🧹 Cleaning Service Booking System

[![Java](https://img.shields.io/badge/Java-17-blue)](https://openjdk.org)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.2-brightgreen)](https://spring.io)
[![PostgreSQL](https://img.shields.io/badge/PostgreSQL-16-blue)](https://postgresql.org)

Production-grade RESTful booking system for a cleaning service company with 25 cleaners across 5 vehicles.

---

## Architecture Overview

```
CLIENT (HTTP)
    │
CONTROLLER LAYER (REST API)
    AvailabilityController  │  BookingController
    Bean Validation + custom @ValidDuration
    │
SERVICE LAYER (Business Logic)
    AvailabilityService  │  BookingService
    BookingValidationService  │  CleanerSelectionService
    TimeSlotUtil
    │
REPOSITORY LAYER (Spring Data JPA)
    BookingRepository  │  CleanerRepository  │  VehicleRepository
    Custom JPQL with compound indexes
    │
DATABASE (PostgreSQL 16)
    Flyway migrations  │  Optimistic locking  │  Compound indexes
```

### Design Patterns

| Pattern | Where | Why |
|---|---|---|
| Repository | `*Repository` | Decouples data access |
| Service Layer | `*Service` | Single responsibility |
| DTO | `dto/request`, `dto/response` | Prevents domain leakage |
| Strategy | `CleanerSelectionService` | Encapsulated, swappable algorithm |

---

## Database Schema (ER Diagram)

```
vehicles ──────────────────────────────────────────
  id (PK), plate (UQ), created_at, updated_at
       │ 1:5
cleaners ──────────────────────────────────────────
  id (PK), name, email (UQ), vehicle_id (FK), active
       │ M:N
booking_cleaners (junction) ───────────────────────
  id (PK), booking_id (FK), cleaner_id (FK)
       │
bookings ───────────────────────────────────────────
  id (PK), start_date_time, end_date_time
  duration_hours CHECK(IN 2,4)
  required_cleaners CHECK(BETWEEN 1 AND 3)
  vehicle_id (FK), status, version (OL)
  customer_name, customer_email, notes
```

---

## Quick Start

### Run with Docker (recommended)
```bash
git clone https://github.com/sumantrai/cleaning-service.git
cd cleaning-service
docker compose up --build
```

- App: http://localhost:8080
- Swagger UI: http://localhost:8080/swagger-ui.html
- pgAdmin: http://localhost:5050 (with --profile tools)

### Run locally
```bash
docker compose up postgres -d
./mvnw spring-boot:run
```

### Run Tests
```bash
./mvnw test -Dspring.profiles.active=test
```

---

## API Reference

### Availability

```
GET /api/v1/availability?date=2025-04-07
    → Mode A: all cleaners + free slots

GET /api/v1/availability?date=2025-04-07&startTime=09:00&durationHours=2
    → Mode B: cleaners free for exact window
```

### Bookings

```
POST   /api/v1/bookings        Create booking
GET    /api/v1/bookings/{id}   Get booking
PATCH  /api/v1/bookings/{id}   Update booking
DELETE /api/v1/bookings/{id}   Cancel booking
```

---

## Sample API Calls

```bash
# Check availability
curl "http://localhost:8080/api/v1/availability?date=2025-04-07"

# Create booking
curl -X POST http://localhost:8080/api/v1/bookings \
  -H "Content-Type: application/json" \
  -d '{
    "startDateTime": "2025-04-07T09:00:00",
    "durationHours": 2,
    "requiredCleaners": 2,
    "customerName": "Jane Smith",
    "customerEmail": "jane@example.com"
  }'

# Update time
curl -X PATCH http://localhost:8080/api/v1/bookings/1 \
  -H "Content-Type: application/json" \
  -d '{"startDateTime": "2025-04-07T14:00:00"}'

# Cancel
curl -X DELETE http://localhost:8080/api/v1/bookings/1
```

---

## Business Rules

- Work hours: 08:00 - 22:00 only
- No bookings on Fridays
- 30-minute break between consecutive bookings per cleaner
- Duration: 2 or 4 hours only
- 1-3 cleaners per booking; if more than 1, all must be from the same vehicle
- Concurrent protection via optimistic + pessimistic locking

---

## Cleaner Selection Algorithm

Complexity: O(C + V) where C=25 cleaners, V=5 vehicles → effectively O(1)

```
1. Query available cleaners in buffered window [start-30m, end+30m]  O(C)
2. Group by vehicle_id                                                O(C)
3. Filter groups with >= requiredCount cleaners                       O(V)
4. Pick group with MOST available cleaners (greedy flexibility)       O(V)
5. Within group, pick N with fewest active bookings (load balance)   O(N log N)
```

---

## Concurrency Strategy

1. Optimistic Locking (@Version on Booking) - detects concurrent modifications → HTTP 409
2. Pessimistic Locking (PESSIMISTIC_WRITE on updates) - prevents phantom reads during update
3. SERIALIZABLE isolation on createBooking - prevents phantom inserts in race conditions

---

## Tech Stack

| Component | Technology |
|-----------|-----------|
| Runtime | Java 17, Spring Boot 3.2 |
| Build | Maven 3.9 |
| Database | PostgreSQL 16 |
| ORM | Spring Data JPA / Hibernate 6 |
| Migrations | Flyway |
| API Docs | SpringDoc OpenAPI 3 |
| Testing | JUnit 5, Mockito, AssertJ, H2 |
| Containers | Docker, Docker Compose |
