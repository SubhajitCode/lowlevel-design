# Hotel Management System with Role-Based Access Control

A comprehensive hotel management system built using Java and OOP design patterns, featuring Admin/User roles.

## Features Implemented

- ✅ **Role-Based Access Control** - Admin and User roles with different permissions
- ✅ **Admin Operations** - Room management, user management, system reporting
- ✅ **User Operations** - Guest registration, room booking, payment processing
- ✅ Guest booking system with check-in/check-out functionality
- ✅ Different room types (Single, Double, Deluxe, Suite)
- ✅ Room availability and reservation status management
- ✅ Guest information and room assignments
- ✅ Multiple payment methods (Cash, Credit Card, Online)
- ✅ Concurrent booking support with data consistency
- ✅ Reporting and analytics features
- ✅ Scalable architecture for large number of rooms and guests
- ✅ **Security Controls** - Role-based access validation, authorization checks

## Design Patterns Used

### 1. **Singleton Pattern** (`HotelService`)
- Ensures single instance of hotel management service
- Thread-safe implementation for concurrent access
- Centralized management of rooms, guests, and bookings

### 2. **Factory Pattern** (`RoomFactory`)
- Creates different types of rooms based on RoomType enum
- Encapsulates room creation logic
- Easy to extend with new room types

### 3. **Strategy Pattern** (`PaymentStrategy`)
- Multiple payment strategies (Cash, Credit Card, Online)
- Runtime selection of payment method
- Easy to add new payment methods

### 4. **Observer Pattern** (`RoomObserver`, `RoomObservable`)
- Guests observe room status changes
- Automatic notifications for room availability
- Decoupled notification system

### 5. **State Pattern** (`RoomState`)
- Different room states (Available, Occupied, Reserved, Maintenance)
- State-specific behavior for room operations
- Clean state transitions

## Project Structure

```
src/main/java/org/hotelMgmt/
├── Main.java                          # Application entry point
├── models/                            # Core data models
│   ├── Guest.java                     # Guest entity with observer support
│   ├── Room.java                      # Room entity with state management
│   ├── Booking.java                   # Booking entity
│   └── Payment.java                   # Payment entity
├── enums/                            # Enumerations
│   ├── RoomType.java                  # Room types with pricing
│   ├── RoomStatus.java                # Room statuses
│   ├── BookingStatus.java              # Booking statuses
│   └── PaymentMethod.java             # Payment methods
├── singleton/                         # Singleton pattern
│   └── HotelService.java             # Central hotel management
├── factory/                           # Factory pattern
│   └── RoomFactory.java              # Room creation factory
├── strategy/                          # Strategy pattern
│   ├── PaymentStrategy.java            # Payment strategy interface
│   ├── CashPayment.java               # Cash payment implementation
│   ├── CreditCardPayment.java         # Credit card payment
│   └── OnlinePayment.java            # Online payment
├── observer/                          # Observer pattern
│   ├── RoomObserver.java              # Observer interface
│   └── RoomObservable.java            # Observable base class
├── state/                             # State pattern
│   ├── RoomState.java                 # State interface
│   ├── AvailableState.java             # Available room state
│   ├── OccupiedState.java             # Occupied room state
│   ├── ReservedState.java             # Reserved room state
│   └── MaintenanceState.java          # Maintenance state
└── service/                           # Service layer
    ├── BookingService.java             # Booking management
    ├── RoomService.java                # Room management
    └── PaymentService.java             # Payment management
```

## How to Run

### Prerequisites
- Java 21 or higher
- Maven 3.6.0 or higher

### Build and Run
```bash
# Compile the project
mvn clean compile

# Run the application
mvn exec:java -Dexec.mainClass="org.hotelMgmt.Main"

# Run tests
mvn test
```

### Demo Output
The application demonstrates:
1. **Hotel setup with 6 rooms**
2. **Admin operations** - Room management, user management, system reporting
3. **User operations** - Guest registration, room booking, payment processing
4. **Payment processing** (Credit Card, Online)
5. **Check-in/check-out operations**
6. **Hotel and payment reports**
7. **Design pattern demonstrations**
8. **Role-based access control** with security validation

## Key Features Demonstrated

### Concurrency Support
- Thread-safe singleton implementation
- ConcurrentHashMap for data storage
- Concurrent room bookings

### Data Consistency
- State pattern ensures valid room transitions
- Immutable booking objects
- Atomic operations where needed

### Scalability
- Factory pattern for easy room type extension
- Strategy pattern for payment method additions
- Observer pattern for decoupled notifications

### Reporting
- Hotel status reports
- Room utilization analytics
- Payment revenue tracking
- Method-specific payment statistics

## Test Coverage

Comprehensive JUnit tests covering:
- ✅ Model classes (Guest, Room, Booking, Payment)
- ✅ Design patterns (Singleton, Factory, Strategy)
- ✅ Service layer functionality
- ✅ Edge cases and error scenarios

**Total Tests: 37**  
**All Tests Passing: ✅**

## Technical Highlights

- **Java 21** with modern language features
- **Maven** build system with JUnit 5 testing
- **OOP Principles**: Encapsulation, Inheritance, Polymorphism, Abstraction
- **SOLID Principles**: Single Responsibility, Open/Closed, Dependency Inversion
- **Design Patterns**: Creational, Structural, Behavioral patterns
- **Thread Safety**: Concurrent data structures and synchronized methods
- **Role-Based Security**: Authorization checks, access control, privilege separation

This implementation provides a solid foundation for a production hotel management system while clearly demonstrating how different design patterns solve specific problems in the hotel domain.