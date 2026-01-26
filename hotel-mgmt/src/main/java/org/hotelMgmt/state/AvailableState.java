package org.hotelMgmt.state;

import org.hotelMgmt.models.Room;
import org.hotelMgmt.models.Guest;
import org.hotelMgmt.enums.RoomStatus;

public class AvailableState implements RoomState {
    @Override
    public boolean book(Room room) {
        room.setState(new ReservedState());
        return true;
    }

    @Override
    public boolean checkIn(Room room, Guest guest) {
        room.setCurrentGuest(guest);
        room.setState(new OccupiedState());
        return true;
    }

    @Override
    public boolean checkOut(Room room) {
        return false;
    }

    @Override
    public void maintain(Room room) {
        room.setState(new MaintenanceState());
    }

    @Override
    public void setAvailable(Room room) {
    }

    @Override
    public RoomStatus getStatus() {
        return RoomStatus.AVAILABLE;
    }
}