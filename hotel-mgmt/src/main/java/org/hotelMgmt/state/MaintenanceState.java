package org.hotelMgmt.state;

import org.hotelMgmt.models.Room;
import org.hotelMgmt.models.Guest;
import org.hotelMgmt.enums.RoomStatus;

public class MaintenanceState implements RoomState {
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
        return false;
    }

    @Override
    public void maintain(Room room) {
    }

    @Override
    public void setAvailable(Room room) {
        room.setState(new AvailableState());
    }

    @Override
    public RoomStatus getStatus() {
        return RoomStatus.MAINTENANCE;
    }
}