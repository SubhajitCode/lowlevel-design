package org.hotelMgmt.state;

import org.hotelMgmt.models.Room;
import org.hotelMgmt.models.Guest;
import org.hotelMgmt.enums.RoomStatus;

public interface RoomState {
    boolean book(Room room);
    boolean checkIn(Room room, Guest guest);
    boolean checkOut(Room room);
    void maintain(Room room);
    void setAvailable(Room room);
    RoomStatus getStatus();
}