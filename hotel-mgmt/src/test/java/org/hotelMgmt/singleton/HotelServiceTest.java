package org.hotelMgmt.singleton;

import org.hotelMgmt.models.Room;
import org.hotelMgmt.models.Guest;
import org.hotelMgmt.enums.RoomType;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import static org.junit.jupiter.api.Assertions.*;

class HotelServiceTest {
    private HotelService hotelService1;
    private HotelService hotelService2;

    @BeforeEach
    void setUp() {
        hotelService1 = HotelService.getInstance();
        hotelService2 = HotelService.getInstance();
    }

    @Test
    void testSingletonProperty() {
        assertSame(hotelService1, hotelService2, "Both instances should be the same");
    }

    @Test
    void testAddRoom() {
        Room room = new Room("101", RoomType.SINGLE, 1);
        hotelService1.addRoom(room);
        assertEquals(1, hotelService1.getAllRooms().size());
        assertEquals(room, hotelService1.getRoom("101"));
    }

    @Test
    void testAddGuest() {
        Guest guest = new Guest("G001", "John Doe", "john@email.com", "1234567890", "123 Main St");
        hotelService1.addGuest(guest);
        assertEquals(1, hotelService1.getAllGuests().size());
        assertEquals(guest, hotelService1.getGuest("G001"));
    }

    @Test
    void testGetAvailableRooms() {
        Room room1 = new Room("101", RoomType.SINGLE, 1);
        Room room2 = new Room("102", RoomType.SINGLE, 1);
        hotelService1.addRoom(room1);
        hotelService1.addRoom(room2);
        
        assertEquals(2, hotelService1.getAvailableRooms().size());
    }

    @Test
    void testHotelName() {
        assertEquals("Grand Hotel", hotelService1.getHotelName());
    }
}