package org.hotelMgmt.models;

import org.hotelMgmt.enums.RoomType;
import org.hotelMgmt.enums.RoomStatus;
import org.hotelMgmt.state.RoomState;
import org.hotelMgmt.state.AvailableState;
import org.hotelMgmt.state.OccupiedState;
import org.hotelMgmt.state.ReservedState;
import org.hotelMgmt.state.MaintenanceState;

public class Room {
    private String roomNumber;
    private RoomType roomType;
    private RoomStatus status;
    private double price;
    private RoomState currentState;
    private Guest currentGuest;
    private int floorNumber;

    public Room(String roomNumber, RoomType roomType, int floorNumber) {
        this.roomNumber = roomNumber;
        this.roomType = roomType;
        this.floorNumber = floorNumber;
        this.price = roomType.getBasePrice();
        this.status = RoomStatus.AVAILABLE;
        this.currentState = new AvailableState();
        this.currentGuest = null;
    }

    public String getRoomNumber() { return roomNumber; }
    public RoomType getRoomType() { return roomType; }
    public RoomStatus getStatus() { return status; }
    public double getPrice() { return price; }
    public Guest getCurrentGuest() { return currentGuest; }
    public int getFloorNumber() { return floorNumber; }

    public void setPrice(double price) { this.price = price; }
    public void setCurrentGuest(Guest currentGuest) { this.currentGuest = currentGuest; }

    public void setState(RoomState state) {
        this.currentState = state;
        this.status = state.getStatus();
    }

    public boolean book() {
        return currentState.book(this);
    }

    public boolean checkIn(Guest guest) {
        return currentState.checkIn(this, guest);
    }

    public boolean checkOut() {
        return currentState.checkOut(this);
    }

    public void maintain() {
        currentState.maintain(this);
    }

    public void setAvailable() {
        currentState.setAvailable(this);
    }

    @Override
    public String toString() {
        return "Room{" +
                "roomNumber='" + roomNumber + '\'' +
                ", roomType=" + roomType +
                ", status=" + status +
                ", price=" + price +
                ", floorNumber=" + floorNumber +
                (currentGuest != null ? ", currentGuest=" + currentGuest.getName() : "") +
                '}';
    }
}