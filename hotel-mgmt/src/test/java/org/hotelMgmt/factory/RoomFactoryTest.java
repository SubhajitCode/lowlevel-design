package org.hotelMgmt.factory;

import org.hotelMgmt.models.Room;
import org.hotelMgmt.enums.RoomType;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import static org.junit.jupiter.api.Assertions.*;

class RoomFactoryTest {
    private Room room;

    @Test
    void testCreateRoom() {
        room = RoomFactory.createRoom("101", RoomType.SINGLE, 1);
        assertEquals("101", room.getRoomNumber());
        assertEquals(RoomType.SINGLE, room.getRoomType());
        assertEquals(1, room.getFloorNumber());
        assertEquals(50.0, room.getPrice());
    }

    @Test
    void testCreateSingleRoom() {
        room = RoomFactory.createSingleRoom("201", 2);
        assertEquals("201", room.getRoomNumber());
        assertEquals(RoomType.SINGLE, room.getRoomType());
        assertEquals(2, room.getFloorNumber());
        assertEquals(50.0, room.getPrice());
    }

    @Test
    void testCreateDoubleRoom() {
        room = RoomFactory.createDoubleRoom("202", 2);
        assertEquals("202", room.getRoomNumber());
        assertEquals(RoomType.DOUBLE, room.getRoomType());
        assertEquals(2, room.getFloorNumber());
        assertEquals(80.0, room.getPrice());
    }

    @Test
    void testCreateDeluxeRoom() {
        room = RoomFactory.createDeluxeRoom("301", 3);
        assertEquals("301", room.getRoomNumber());
        assertEquals(RoomType.DELUXE, room.getRoomType());
        assertEquals(3, room.getFloorNumber());
        assertEquals(120.0, room.getPrice());
    }

    @Test
    void testCreateSuiteRoom() {
        room = RoomFactory.createSuiteRoom("401", 4);
        assertEquals("401", room.getRoomNumber());
        assertEquals(RoomType.SUITE, room.getRoomType());
        assertEquals(4, room.getFloorNumber());
        assertEquals(200.0, room.getPrice());
    }
}