package org.hotelMgmt.models;

import org.hotelMgmt.observer.RoomObserver;
import org.hotelMgmt.enums.RoomType;
import org.hotelMgmt.enums.BookingStatus;
import org.hotelMgmt.enums.PaymentMethod;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import static org.junit.jupiter.api.Assertions.*;

class GuestTest {
    private Guest guest;

    @BeforeEach
    void setUp() {
        guest = new Guest("G001", "John Doe", "john@email.com", "1234567890", "123 Main St");
    }

    @Test
    void testGuestCreation() {
        assertEquals("G001", guest.getId());
        assertEquals("John Doe", guest.getName());
        assertEquals("john@email.com", guest.getEmail());
        assertEquals("1234567890", guest.getPhoneNumber());
        assertEquals("123 Main St", guest.getAddress());
        assertTrue(guest.getNotifications().isEmpty());
    }

    @Test
    void testObserverUpdate() {
        guest.update("101", "Available");
        assertEquals(1, guest.getNotifications().size());
        assertEquals("Room 101 is now Available", guest.getNotifications().get(0));
    }

    @Test
    void testMultipleNotifications() {
        guest.update("101", "Available");
        guest.update("102", "Occupied");
        assertEquals(2, guest.getNotifications().size());
    }
}