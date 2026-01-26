package org.hotelMgmt.factory;

import org.hotelMgmt.models.Room;
import org.hotelMgmt.enums.RoomType;

public class RoomFactory {
    public static Room createRoom(String roomNumber, RoomType roomType, int floorNumber) {
        return new Room(roomNumber, roomType, floorNumber);
    }

    public static Room createSingleRoom(String roomNumber, int floorNumber) {
        return new Room(roomNumber, RoomType.SINGLE, floorNumber);
    }

    public static Room createDoubleRoom(String roomNumber, int floorNumber) {
        return new Room(roomNumber, RoomType.DOUBLE, floorNumber);
    }

    public static Room createDeluxeRoom(String roomNumber, int floorNumber) {
        return new Room(roomNumber, RoomType.DELUXE, floorNumber);
    }

    public static Room createSuiteRoom(String roomNumber, int floorNumber) {
        return new Room(roomNumber, RoomType.SUITE, floorNumber);
    }
}