package org.hotelMgmt.models;

import org.hotelMgmt.enums.BookingStatus;
import org.hotelMgmt.enums.RoomType;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDate;

class BookingTest {
    private Guest guest;
    private Room room;
    private Booking booking;

    @BeforeEach
    void setUp() {
        guest = new Guest("G001", "John Doe", "john@email.com", "1234567890", "123 Main St");
        room = new Room("101", RoomType.SINGLE, 1);
        LocalDate checkIn = LocalDate.now();
        LocalDate checkOut = checkIn.plusDays(3);
        booking = new Booking("BK001", guest, room, checkIn, checkOut);
    }

    @Test
    void testBookingCreation() {
        assertEquals("BK001", booking.getBookingId());
        assertEquals(guest, booking.getGuest());
        assertEquals(room, booking.getRoom());
        assertEquals(BookingStatus.REQUESTED, booking.getStatus());
    }

    @Test
    void testTotalAmountCalculation() {
        long nights = java.time.temporal.ChronoUnit.DAYS.between(booking.getCheckInDate(), booking.getCheckOutDate());
        double expected = nights * room.getPrice();
        assertEquals(expected, booking.getTotalAmount());
    }

    @Test
    void testConfirmBooking() {
        booking.confirmBooking();
        assertEquals(BookingStatus.CONFIRMED, booking.getStatus());
    }

    @Test
    void testCheckIn() {
        booking.confirmBooking();
        booking.checkIn();
        assertEquals(BookingStatus.CHECKED_IN, booking.getStatus());
    }

    @Test
    void testCheckOut() {
        booking.confirmBooking();
        booking.checkIn();
        booking.checkOut();
        assertEquals(BookingStatus.CHECKED_OUT, booking.getStatus());
    }

    @Test
    void testCancelBooking() {
        booking.cancelBooking();
        assertEquals(BookingStatus.CANCELLED, booking.getStatus());
    }

    @Test
    void testToString() {
        String bookingString = booking.toString();
        assertTrue(bookingString.contains("BK001"));
        assertTrue(bookingString.contains(guest.getName()));
        assertTrue(bookingString.contains("101"));
    }
}