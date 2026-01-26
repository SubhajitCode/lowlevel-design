package org.hotelMgmt.service;

import org.hotelMgmt.singleton.HotelService;
import org.hotelMgmt.service.BookingService;
import org.hotelMgmt.service.PaymentService;
import org.hotelMgmt.models.User;
import org.hotelMgmt.models.Guest;
import org.hotelMgmt.models.Room;
import org.hotelMgmt.models.Booking;
import org.hotelMgmt.models.Payment;
import org.hotelMgmt.enums.RoomType;
import org.hotelMgmt.enums.UserRole;
import org.hotelMgmt.enums.PaymentMethod;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDate;

class UserServiceTest {
    private HotelService hotelService;
    private BookingService bookingService;
    private PaymentService paymentService;
    private UserService userService;
    private RoomService roomService;
    private User regularUser;
    private User adminUser;
    private Guest testGuest;

    @BeforeEach
    void setUp() {
        hotelService = HotelService.getInstance("Test Hotel", 5);
        roomService = new RoomService(hotelService);
        bookingService = new BookingService(hotelService);
        paymentService = new PaymentService(hotelService);
        userService = new UserService(hotelService, bookingService, paymentService);
        regularUser = new User("USR001", "user", "pass123", "user@email.com", "Regular User", UserRole.USER);
        adminUser = new User("ADM001", "admin", "admin123", "admin@email.com", "Admin User", UserRole.ADMIN);
        testGuest = new Guest("G001", "Test Guest", "guest@email.com", "1234567890", "123 Guest St");
        
        hotelService.addGuest(testGuest);
        hotelService.addObserver(testGuest);
    }

    @Test
    void testValidateUserAccess() {
        assertTrue(userService.validateUserAccess(regularUser));
        assertTrue(userService.validateUserAccess(adminUser));
        assertFalse(userService.validateUserAccess(null));
    }

    @Test
    void testSearchAvailableRooms() {
        hotelService.addRoom(new Room("401", RoomType.SINGLE, 4));
        
        userService.searchAvailableRooms(regularUser, null, null, 0);
        
        var availableRooms = hotelService.getAvailableRooms();
        assertFalse(availableRooms.isEmpty());
    }

    @Test
    void testCreateBooking() {
        Room room = roomService.addRoom("401", RoomType.SINGLE, 4);
        LocalDate checkIn = LocalDate.now().plusDays(1);
        LocalDate checkOut = checkIn.plusDays(2);
        
        Booking booking = userService.createBooking(regularUser, "G001", "401", checkIn, checkOut);
        
        assertNotNull(booking);
        assertEquals("G001", booking.getGuest().getId());
        assertEquals("401", booking.getRoom().getRoomNumber());
    }

    @Test
    void testCreateBookingUnauthorized() {
        hotelService.addRoom(new Room("401", RoomType.SINGLE, 4));
        LocalDate checkIn = LocalDate.now().plusDays(1);
        LocalDate checkOut = checkIn.plusDays(2);
        
        assertThrows(SecurityException.class, () -> {
            userService.createBooking(adminUser, "G001", "401", checkIn, checkOut);
        });
    }

    @Test
    void testCancelBooking() {
        hotelService.addRoom(new Room("401", RoomType.SINGLE, 4));
        LocalDate checkIn = LocalDate.now().plusDays(1);
        LocalDate checkOut = checkIn.plusDays(2);
        Booking booking = bookingService.createBooking("G001", "401", checkIn, checkOut);
        
        assertTrue(userService.cancelBooking(regularUser, booking.getBookingId()));
    }

    @Test
    void testCancelBookingUnauthorized() {
        hotelService.addRoom(new Room("401", RoomType.SINGLE, 4));
        LocalDate checkIn = LocalDate.now().plusDays(1);
        LocalDate checkOut = checkIn.plusDays(2);
        Booking booking = bookingService.createBooking("G001", "401", checkIn, checkOut);
        
        assertThrows(SecurityException.class, () -> {
            userService.cancelBooking(adminUser, booking.getBookingId());
        });
    }

    @Test
    void testMakePayment() {
        hotelService.addRoom(new Room("401", RoomType.SINGLE, 4));
        LocalDate checkIn = LocalDate.now().plusDays(1);
        LocalDate checkOut = checkIn.plusDays(2);
        Booking booking = bookingService.createBooking("G001", "401", checkIn, checkOut);
        
        Payment payment = userService.makePayment(regularUser, booking.getBookingId(), PaymentMethod.CASH);
        
        assertNotNull(payment);
        assertEquals(PaymentMethod.CASH, payment.getPaymentMethod());
        assertTrue(payment.isCompleted());
    }

    @Test
    void testMakePaymentUnauthorized() {
        hotelService.addRoom(new Room("401", RoomType.SINGLE, 4));
        LocalDate checkIn = LocalDate.now().plusDays(1);
        LocalDate checkOut = checkIn.plusDays(2);
        Booking booking = bookingService.createBooking("G001", "401", checkIn, checkOut);
        
        assertThrows(SecurityException.class, () -> {
            userService.makePayment(adminUser, booking.getBookingId(), PaymentMethod.CASH);
        });
    }

    @Test
    void testRegisterGuest() {
        Guest newGuest = userService.registerGuest(regularUser, "G002", "New Guest", 
                "newguest@email.com", "9876543210", "456 New Guest St");
        
        assertNotNull(newGuest);
        assertEquals("G002", newGuest.getId());
        assertEquals("New Guest", newGuest.getName());
        assertEquals("newguest@email.com", newGuest.getEmail());
    }

    @Test
    void testViewMyBookings() {
        hotelService.addRoom(new Room("401", RoomType.SINGLE, 4));
        LocalDate checkIn = LocalDate.now().plusDays(1);
        LocalDate checkOut = checkIn.plusDays(2);
        bookingService.createBooking("G001", "401", checkIn, checkOut);
        
        var userBookings = userService.viewMyBookings(regularUser);
        assertEquals(1, userBookings.size());
    }

    @Test
    void testViewMyPayments() {
        hotelService.addRoom(new Room("401", RoomType.SINGLE, 4));
        LocalDate checkIn = LocalDate.now().plusDays(1);
        LocalDate checkOut = checkIn.plusDays(2);
        Booking booking = bookingService.createBooking("G001", "401", checkIn, checkOut);
        paymentService.createPayment(booking.getBookingId(), PaymentMethod.CREDIT_CARD);
        
        var userPayments = userService.viewMyPayments(regularUser);
        assertEquals(1, userPayments.size());
    }

    @Test
    void testGetUserReport() {
        String report = userService.getUserReport(regularUser);
        
        assertNotNull(report);
        assertTrue(report.contains("User Report for Regular User"));
        assertTrue(report.contains("User ID: USR001"));
        assertTrue(report.contains("Email: user@email.com"));
        assertTrue(report.contains("Role: Regular User"));
    }
}