package org.hotelMgmt.models;

import org.hotelMgmt.enums.BookingStatus;
import org.hotelMgmt.enums.RoomType;
import org.hotelMgmt.enums.PaymentMethod;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDate;

class PaymentTest {
    private Guest guest;
    private Room room;
    private Booking booking;
    private Payment payment;

    @BeforeEach
    void setUp() {
        guest = new Guest("G001", "John Doe", "john@email.com", "1234567890", "123 Main St");
        room = new Room("101", RoomType.SINGLE, 1);
        LocalDate checkIn = LocalDate.now();
        LocalDate checkOut = checkIn.plusDays(3);
        booking = new Booking("BK001", guest, room, checkIn, checkOut);
        booking.confirmBooking();
        payment = new Payment("PAY001", booking, PaymentMethod.CREDIT_CARD);
    }

    @Test
    void testPaymentCreation() {
        assertEquals("PAY001", payment.getPaymentId());
        assertEquals(booking, payment.getBooking());
        assertEquals(PaymentMethod.CREDIT_CARD, payment.getPaymentMethod());
        assertEquals(booking.getTotalAmount(), payment.getAmount());
        assertFalse(payment.isCompleted());
        assertNull(payment.getTransactionId());
    }

    @Test
    void testPaymentCompletion() {
        payment.setCompleted(true);
        assertTrue(payment.isCompleted());
        assertNotNull(payment.getTransactionId());
    }

    @Test
    void testToString() {
        String paymentString = payment.toString();
        assertTrue(paymentString.contains("PAY001"));
        assertTrue(paymentString.contains("BK001"));
        assertTrue(paymentString.contains("CREDIT_CARD"));
    }
}