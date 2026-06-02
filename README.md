# Hotel Reservation System

A Java/Spring Boot hotel reservation application being migrated from a console-based OOP demo into a REST API server. It demonstrates how to manage rooms, customers, and reservations while preventing double bookings.

## Project Structure

```text
src/
|-- Main.java                  # Example usage and feature demonstrations
|-- model/                     # Domain entities
|   |-- Customer.java          # Customer information
|   |-- Room.java              # Room details and status
|   |-- Reservation.java       # Booking records
|   |-- Priceable.java         # Price calculation interface
|   |-- RoomType.java          # Room type enumeration
|   |-- RoomStatus.java        # Room status enumeration
|   `-- ReservationStatus.java # Reservation status enumeration
|-- service/
|   `-- ReservationService.java # Core business logic
`-- test/
    `-- service/
        `-- ReservationServiceTest.java # Unit tests (JUnit 5)

sql/schema.sql                 # Database schema (for future integration)
diagrams/uml-class-diagram.plantuml # UML class diagram
pom.xml                        # Maven build configuration
```

## What This Application Does

The system manages a hotel's room inventory and reservations. Key features include:

- **Room Management** - Add rooms and retrieve room information
- **Customer Management** - Store and manage customer records
- **Availability Checking** - Check if specific rooms are available for requested dates
- **Reservation Booking** - Create reservations while preventing overlapping bookings
- **Reservation Queries** - Find reservations by customer, date range, or ID
- **Cancellations** - Cancel reservations with proper status tracking

## Main.java - Example Usage

`Main.java` demonstrates the system in action by:

1. Creating sample rooms (with types and price per night)
2. Creating sample customers
3. Listing all available rooms for a date range
4. Creating valid reservations
5. Rejecting overlapping bookings (double-booking prevention)
6. Looking up reservations by customer
7. Looking up reservations by date range
8. Canceling reservations

When executed, the program prints each operation result, showing how the system handles real-world scenarios.

## Running the Application

### Requirements
- **Java 17** (configured in `pom.xml`)
- **Maven 3.8.1 or newer** (3.9.x recommended)

### Build and run (Spring Boot Server)
The Spring Boot server currently exposes a health endpoint. The reservation REST endpoints are being added incrementally. Until those endpoints are implemented, the original Main class can still be run as an optional console demo of the in-memory reservation logic.

```bash
mvn spring-boot:run
```

or, using Maven Wrapper:

```bash
./mvnw spring-boot:run
```
Windows:

```bash
mvnw.cmd spring-boot:run
```

Then verify:

```bash
curl http://localhost:8080/health
```

### Run tests

```bash
mvn test
```

### Optional demo mode: old Main class
The REST API is being added incrementally. The original `Main` class can still be used as a console demo for the in-memory reservation logic. The current server only exposes `/health` route for now.

```bash
mvn clean compile
java -cp target/classes com.vmanx.hotelreservation.Main
```


## Testing

Unit tests validate core business logic using **JUnit 5.12.2** and Maven Surefire.

Run tests with:

```bash
mvn test
```

**Test Coverage** (6 test cases):

- Successful reservation creation with valid dates
- Prevention of overlapping/double-booked reservations (single-threaded)
- Rejection of reservations for out-of-service rooms
- Invalid date range validation (checkout before checkin)
- Reservation cancellation and room availability after cancel
- Reservation search by customer

## Implementation Highlights

- **In-memory storage** - Data stored in memory for simplicity; architecture supports easy database integration via the provided SQL schema
- **UUID identifiers** - All entities use UUID for robust identification and security
- **Overlap detection** - Prevents double bookings by validating date conflicts
- **Complete history** - Maintains full reservation history with status tracking (cancelled reservations preserved)
- **Java libraries** - Uses `java.time.LocalDate`, `java.util.UUID`, `java.util.ArrayList`, `java.util.Optional`, and Stream API (`.toList()` requires Java 16+)
- **Maven build system** - `pom.xml` configured with compiler plugin (3.14.0) and Surefire test runner (3.5.3)
- **Defensive programming** - Null checks, input validation, data encapsulation with defensive copying

## Extra Features

Beyond the core requirements:

- **Priceable interface** - Enables flexible price calculations across different entities
- **UUID-based identification** - Provides unique, secure identifiers for all records
- **Status enums** - Clean tracking of room and reservation states (READY, OUT_OF_SERVICE, CONFIRMED, CANCELLED)
- **Historical data** - Cancelled reservations are preserved for audit trails, not deleted
- **Price utilities** - Automatic total price calculation and night count methods
- **Comprehensive tests** - JUnit 5 test suite covering all major scenarios and edge cases
- **Defensive programming** - Null checks, input validation, and data encapsulation

## Future Improvements

- **Logging** - Introduce structured application logging to track reservation creation, cancellation events, validation failures, and unexpected runtime errors for easier debugging and monitoring.
- **REST API** - Expose the core reservation features through REST endpoints so external clients can create reservations, check availability, cancel bookings, and query customer booking history.
- **SQL Database Integration** - Replace the current in-memory storage with a relational database such as MySQL or PostgreSQL using the provided schema as a starting point, enabling persistent data storage and easier scalability.
- **Thread Safety** - Protect shared reservation data from concurrent access issues by introducing synchronization, thread-safe collections, or transactional database operations to prevent race conditions during booking and cancellation.

## Tools and Resources Used

### ChatGPT
Used as an auxiliary tool to verify object-oriented design principles, validate the completeness of functionalities, and improve code structure.

### GitHub Copilot & Visual Studio Code
Used for code development and as supporting tools during code implementation, providing intelligent code suggestions and debugging capabilities.

### PlantUML
Used to create the UML Class Diagram for visual representation of the system architecture and relationships between classes.

### Java Documentation
Used as a reference for core Java libraries including LocalDate, ChronoUnit, List, ArrayList, Optional, UUID, and Stream API.
- Reference: https://docs.oracle.com/en/java/javase/17/docs/api/

### JUnit 5
Used to create unit tests for validating business logic and system behavior.
- Reference: https://docs.junit.org/5.5.0/user-guide/

### Maven
Used for project build management, dependency handling, and test execution.
- Reference: https://maven.apache.org/

### Google Gemini
Used for searching examples, understanding basic design practices, and exploring initial ideas about the main entities and structure of a reservation management system.
