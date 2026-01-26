package org.hotelMgmt.singleton;

import org.hotelMgmt.models.Room;
import org.hotelMgmt.models.Guest;
import org.hotelMgmt.models.Booking;
import org.hotelMgmt.observer.RoomObservable;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class HotelService extends RoomObservable {
    private static HotelService instance;
    private final Map<String, Room> rooms;
    private final Map<String, Guest> guests;
    private final Map<String, Booking> bookings;
    private final String hotelName;
    private int totalFloors;

    private HotelService(String hotelName, int totalFloors) {
        this.hotelName = hotelName;
        this.totalFloors = totalFloors;
        this.rooms = new ConcurrentHashMap<>();
        this.guests = new ConcurrentHashMap<>();
        this.bookings = new ConcurrentHashMap<>();
    }

    public static synchronized HotelService getInstance() {
        if (instance == null) {
            instance = new HotelService("Grand Hotel", 5);
        }
        return instance;
    }

    public static synchronized HotelService getInstance(String hotelName, int totalFloors) {
        if (instance == null) {
            instance = new HotelService(hotelName, totalFloors);
        }
        return instance;
    }

    public void addRoom(Room room) {
        rooms.put(room.getRoomNumber(), room);
        notifyObservers(room.getRoomNumber(), "Room added to hotel");
    }

    public void addGuest(Guest guest) {
        guests.put(guest.getId(), guest);
    }

    public void addBooking(Booking booking) {
        bookings.put(booking.getBookingId(), booking);
    }

    public Room getRoom(String roomNumber) {
        return rooms.get(roomNumber);
    }

    public Guest getGuest(String guestId) {
        return guests.get(guestId);
    }

    public Booking getBooking(String bookingId) {
        return bookings.get(bookingId);
    }

    public List<Room> getAllRooms() {
        return new ArrayList<>(rooms.values());
    }

    public List<Guest> getAllGuests() {
        return new ArrayList<>(guests.values());
    }

    public List<Booking> getAllBookings() {
        return new ArrayList<>(bookings.values());
    }

    public List<Room> getAvailableRooms() {
        List<Room> availableRooms = new ArrayList<>();
        for (Room room : rooms.values()) {
            if (room.getStatus().name().equals("AVAILABLE")) {
                availableRooms.add(room);
            }
        }
        return availableRooms;
    }

    public String getHotelName() {
        return hotelName;
    }

    public int getTotalFloors() {
        return totalFloors;
    }

    public void setTotalFloors(int totalFloors) {
        this.totalFloors = totalFloors;
    }

    public void printHotelReport() {
        System.out.println("=== " + hotelName + " Report ===");
        System.out.println("Total Rooms: " + rooms.size());
        System.out.println("Total Guests: " + guests.size());
        System.out.println("Total Bookings: " + bookings.size());
        
        long availableRooms = rooms.values().stream()
                .filter(room -> room.getStatus().name().equals("AVAILABLE"))
                .count();
        System.out.println("Available Rooms: " + availableRooms);
        
        long occupiedRooms = rooms.values().stream()
                .filter(room -> room.getStatus().name().equals("OCCUPIED"))
                .count();
        System.out.println("Occupied Rooms: " + occupiedRooms);
        
        long reservedRooms = rooms.values().stream()
                .filter(room -> room.getStatus().name().equals("RESERVED"))
                .count();
        System.out.println("Reserved Rooms: " + reservedRooms);
        System.out.println("============================");
    }
}