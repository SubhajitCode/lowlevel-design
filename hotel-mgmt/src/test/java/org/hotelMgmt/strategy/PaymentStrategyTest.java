package org.hotelMgmt.strategy;

import org.hotelMgmt.models.Payment;
import org.hotelMgmt.models.Booking;
import org.hotelMgmt.models.Guest;
import org.hotelMgmt.models.Room;
import org.hotelMgmt.enums.RoomType;
import org.hotelMgmt.enums.PaymentMethod;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDate;

class PaymentStrategyTest {
    private Payment payment;
    private Booking booking;

    @BeforeEach
    void setUp() {
        Guest guest = new Guest("G001", "John Doe", "john@email.com", "1234567890", "123 Main St");
        Room room = new Room("101", RoomType.SINGLE, 1);
        LocalDate checkIn = LocalDate.now();
        LocalDate checkOut = checkIn.plusDays(3);
        booking = new Booking("BK001", guest, room, checkIn, checkOut);
        booking.confirmBooking();
    }

    @Test
    void testCashPayment() {
        PaymentStrategy strategy = new CashPayment();
        payment = new Payment("PAY001", booking, PaymentMethod.CASH);
        
        assertTrue(strategy.processPayment(payment));
        assertTrue(payment.isCompleted());
        assertEquals("CASH", strategy.getPaymentMethodType());
    }

    @Test
    void testCashPaymentRefund() {
        PaymentStrategy strategy = new CashPayment();
        payment = new Payment("PAY001", booking, PaymentMethod.CASH);
        strategy.processPayment(payment);
        
        assertTrue(strategy.refundPayment(payment));
        assertFalse(payment.isCompleted());
    }

    @Test
    void testCreditCardPayment() {
        PaymentStrategy strategy = new CreditCardPayment();
        payment = new Payment("PAY002", booking, PaymentMethod.CREDIT_CARD);
        
        assertTrue(strategy.processPayment(payment));
        assertTrue(payment.isCompleted());
        assertEquals("CREDIT_CARD", strategy.getPaymentMethodType());
        assertNotNull(payment.getTransactionId());
    }

    @Test
    void testCreditCardPaymentRefund() {
        PaymentStrategy strategy = new CreditCardPayment();
        payment = new Payment("PAY002", booking, PaymentMethod.CREDIT_CARD);
        strategy.processPayment(payment);
        
        assertTrue(strategy.refundPayment(payment));
        assertFalse(payment.isCompleted());
    }

    @Test
    void testOnlinePayment() {
        PaymentStrategy strategy = new OnlinePayment();
        payment = new Payment("PAY003", booking, PaymentMethod.ONLINE);
        
        assertTrue(strategy.processPayment(payment));
        assertTrue(payment.isCompleted());
        assertEquals("ONLINE", strategy.getPaymentMethodType());
        assertNotNull(payment.getTransactionId());
    }

    @Test
    void testOnlinePaymentRefund() {
        PaymentStrategy strategy = new OnlinePayment();
        payment = new Payment("PAY003", booking, PaymentMethod.ONLINE);
        strategy.processPayment(payment);
        
        assertTrue(strategy.refundPayment(payment));
        assertFalse(payment.isCompleted());
    }
}