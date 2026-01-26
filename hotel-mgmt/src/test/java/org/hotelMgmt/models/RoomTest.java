package org.hotelMgmt.models;

import org.hotelMgmt.enums.RoomType;
import org.hotelMgmt.state.AvailableState;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import static org.junit.jupiter.api.Assertions.*;

class RoomTest {
    private Room room;

    @BeforeEach
    void setUp() {
        room = new Room("101", RoomType.SINGLE, 1);
    }

    @Test
    void testRoomCreation() {
        assertEquals("101", room.getRoomNumber());
        assertEquals(RoomType.SINGLE, room.getRoomType());
        assertEquals(1, room.getFloorNumber());
        assertEquals(50.0, room.getPrice());
        assertNull(room.getCurrentGuest());
        assertEquals("AVAILABLE", room.getStatus().name());
    }

    @Test
    void testRoomBooking() {
        assertTrue(room.book());
        assertEquals("RESERVED", room.getStatus().name());
    }

    @Test
    void testRoomCheckIn() {
        Guest guest = new Guest("G001", "John Doe", "john@email.com", "1234567890", "123 Main St");
        assertTrue(room.checkIn(guest));
        assertEquals("OCCUPIED", room.getStatus().name());
        assertEquals(guest, room.getCurrentGuest());
    }

    @Test
    void testRoomCheckOut() {
        Guest guest = new Guest("G001", "John Doe", "john@email.com", "1234567890", "123 Main St");
        room.checkIn(guest);
        assertTrue(room.checkOut());
        assertEquals("AVAILABLE", room.getStatus().name());
        assertNull(room.getCurrentGuest());
    }

    @Test
	void testRoomMaintenance() {
        room.maintain();
        assertEquals("MAINTENANCE", room.getStatus().name());
    }

    @Test
    void testSetAvailable() {
        room.maintain();
        room.setAvailable();
        assertEquals("AVAILABLE", room.getStatus().name());
    }

    @Test
    void testPriceUpdate() {
        room.setPrice(75.0);
        assertEquals(75.0, room.getPrice());
    }

    @Test
    void testToString() {
        String roomString = room.toString();
        assertTrue(roomString.contains("101"));
        assertTrue(roomString.contains("SINGLE"));
        assertTrue(roomString.contains("AVAILABLE"));
    }
}