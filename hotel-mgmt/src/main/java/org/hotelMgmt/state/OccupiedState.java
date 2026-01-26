package org.hotelMgmt.state;

import org.hotelMgmt.models.Room;
import org.hotelMgmt.models.Guest;
import org.hotelMgmt.enums.RoomStatus;

public class OccupiedState implements RoomState {
    @Override
    public boolean book(Room room) {
        return false;
    }

    @Override
    public boolean checkIn(Room room, Guest guest) {
        return false;
    }

    @Override
    public boolean checkOut(Room room) {
        room.setCurrentGuest(null);
        room.setState(new AvailableState());
        return true;
    }

    @Override
    public void maintain(Room room) {
    }

    @Override
    public void setAvailable(Room room) {
        checkOut(room);
    }

    @Override
    public RoomStatus getStatus() {
        return RoomStatus.OCCUPIED;
    }
}