# Conference Room Booking System

A Spring Boot application to manage conference room bookings with rules like maintenance windows, capacity constraints, and optimal room allocation.

---

## Features

* Book conference rooms based on:
  * Time slot (15-minute intervals)
  * Number of participants
  * Automatic **optimal room selection** (best-fit capacity)
  * Prevent booking during **maintenance windows**
  * Detect and avoid **time conflicts**
  * Suggest **alternative slots** when no rooms are available
  * View available rooms for a given time range

---

## Tech Stack

* Java 17
* Spring Boot 3.x
* Spring Data JPA
* H2 Database (in-memory)
* Maven
* JUnit 5 & Mockito (for testing)

---

## Project Structure

```
src/main/java/com/example/conference
│
├── controller        # REST APIs
├── service           # Business logic
├── repository        # JPA repositories
├── entity            # JPA entities
├── dto               # Request/Response models
├── rules             # Validation logic
└── utility           # Helper classes

src/test/java
└── service           # Unit tests
```

## Booking Flow 

```
                ┌─────────────────────────────┐
                │   User submits booking       │
                │   start, end, people        │
                └─────────────┬──────────────┘
                              │
                              ▼
                ┌─────────────────────────────┐
                │  Normalize start/end time    │
                │  (round to 15-min interval) │
                └─────────────┬──────────────┘
                              │
                              ▼
                ┌─────────────────────────────┐
                │  Create BookingContext       │
                └─────────────┬──────────────┘
                              │
                              ▼
                ┌─────────────────────────────┐
                │  Validate Rules via Validator│
                └─────────────┬──────────────┘
                              │
        ┌─────────────────────┼─────────────────────┐
        ▼                     ▼                     ▼
  CurrentDateRule         TimeOrderRule       FifteenMinuteIntervalRule
        │                     │                     │
       ❌Fail                ❌Fail                ❌Fail
  "Booking only for       "End time must      "Time must be in
    today"                  be after start"    15-minute intervals"
        │                     │                     │
        └───────────────┬───────────────┬────────────┘
                        ▼
                 CapacityRule
                        │
                       ❌Fail
          "Minimum 2 people required"
                        │
                        ▼
                 MaxCapacityRule
                        │
                       ❌Fail
          "Max allowed capacity is X"
                        │
                        ▼
                 MaintenanceRule
                        │
                       ❌Fail
             "Maintenance clash"
                        │
                        ▼
              All validations passed
                        │
                        ▼
            ┌───────────────────────────┐
            │ Find optimal available    │
            │ room by capacity & check  │
            │ conflicts                 │
            └─────────────┬─────────────┘
                          │
         ┌────────────────┴────────────────┐
         ▼                                 ▼
   Room available?                       No room
         │                               available
         ▼                                 │
   Save booking                        Suggest slots
   via BookingRepository                 via SuggestSlotsService
         │                                 │
         ▼                                 ▼
   Return Booking details           Return BookingFailureResponse
```

---

## Prerequisites

* Java 17 installed
* Maven installed
* IDE (IntelliJ / Eclipse recommended)

---

## How to Run the Application

### 1. Clone the repository

```
git clone <your-repo-url>
cd conference-booking
```

---

### 2. Build the project

```
mvn clean install
```

---

### 3. Run the application

```
mvn spring-boot:run
```

OR run the main class:

```
ConferenceBookingApplication.java
```

---

### 4. Access the application

```
http://localhost:8080
```

---

## Running Tests

Run all tests:

```
mvn test
```

Run a specific test:

```
mvn -Dtest=BookingServiceTest test
```

---

## Business Rules

### Booking Rules

* Booking allowed only for **current date**
* Time must be in **15-minute intervals**
* Start time must be before end time

---

### Maintenance Windows

Rooms are unavailable during:

* 09:00 – 09:15
* 13:00 – 13:15
* 17:00 – 17:15

---

### Capacity Rules

* Minimum people: **> 1**
* Maximum: **room capacity**
* System assigns **best-fit room**

---

### Conflict Rules

A booking is rejected if:

```
(start < existingEnd) AND (end > existingStart)
```

---

## Sample APIs (Example)

### 1. Book a Room

```
POST /book
```

**Request:**

```json
{
  "startTime": "10:00",
  "endTime": "10:30",
  "people": 4
}
```

---

### 2. Get Suggestions

```
GET /suggest?start=10:00&end=10:30&people=4
```

---

## Design Highlights

* Uses **First Come, First Served** booking strategy
* Efficient conflict detection using optimized query
* Clean separation of concerns:

    * Validation (`BookingValidator`)
    * Business logic (`BookingService`)
    * Persistence (`Repository`)

---

## Known Edge Cases Handled

* Overlapping bookings
* Maintenance clashes
* Invalid time intervals
* No room availability (suggestions provided)

---

## Future Enhancements

* Add authentication (JWT)
* Add UI (React / Angular)
* Add caching (Redis)
* Add distributed locking (for concurrency)
* Deploy using Docker & Kubernetes

---

## Author

Roopesh Rana

---

## License

This project is for learning and interview preparation purposes.
