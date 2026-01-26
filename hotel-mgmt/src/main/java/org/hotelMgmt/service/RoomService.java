package org.hotelMgmt.service;

import org.hotelMgmt.singleton.HotelService;
import org.hotelMgmt.factory.RoomFactory;
import org.hotelMgmt.models.Room;
import org.hotelMgmt.enums.RoomType;
import java.util.List;
import java.util.stream.Collectors;

public class RoomService {
    private final HotelService hotelService;

    public RoomService(HotelService hotelService) {
        this.hotelService = hotelService;
    }

    public Room addRoom(String roomNumber, RoomType roomType, int floorNumber) {
        Room room = RoomFactory.createRoom(roomNumber, roomType, floorNumber);
        hotelService.addRoom(room);
        return room;
    }

    public boolean removeRoom(String roomNumber) {
        Room room = hotelService.getRoom(roomNumber);
        if (room != null && room.getStatus().name().equals("AVAILABLE")) {
            hotelService.getAllRooms().removeIf(r -> r.getRoomNumber().equals(roomNumber));
            return true;
        }
        return false;
    }

    public List<Room> getAvailableRooms() {
        return hotelService.getAvailableRooms();
    }

    public List<Room> getRoomsByType(RoomType roomType) {
        return hotelService.getAllRooms().stream()
                .filter(room -> room.getRoomType().equals(roomType))
                .collect(Collectors.toList());
    }

    public List<Room> getRoomsByFloor(int floorNumber) {
        return hotelService.getAllRooms().stream()
                .filter(room -> room.getFloorNumber() == floorNumber)
                .collect(Collectors.toList());
    }

    public boolean updateRoomPrice(String roomNumber, double newPrice) {
        Room room = hotelService.getRoom(roomNumber);
        if (room != null) {
            room.setPrice(newPrice);
            return true;
        }
        return false;
    }

    public boolean putRoomUnderMaintenance(String roomNumber) {
        Room room = hotelService.getRoom(roomNumber);
        if (room != null && room.getStatus().name().equals("AVAILABLE")) {
            room.maintain();
            hotelService.notifyObservers(roomNumber, "Under maintenance");
            return true;
        }
        return false;
    }

    public boolean makeRoomAvailable(String roomNumber) {
        Room room = hotelService.getRoom(roomNumber);
        if (room != null && room.getStatus().name().equals("MAINTENANCE")) {
            room.setAvailable();
            hotelService.notifyObservers(roomNumber, "Available for booking");
            return true;
        }
        return false;
    }

    public List<Room> getAllRooms() {
        return hotelService.getAllRooms();
    }

    public Room getRoom(String roomNumber) {
        return hotelService.getRoom(roomNumber);
    }

    public void printRoomStatusReport() {
        System.out.println("=== Room Status Report ===");
        List<Room> allRooms = hotelService.getAllRooms();
        
        System.out.println("Total Rooms: " + allRooms.size());
        
        long available = allRooms.stream().filter(r -> r.getStatus().name().equals("AVAILABLE")).count();
        long occupied = allRooms.stream().filter(r -> r.getStatus().name().equals("OCCUPIED")).count();
        long reserved = allRooms.stream().filter(r -> r.getStatus().name().equals("RESERVED")).count();
        long maintenance = allRooms.stream().filter(r -> r.getStatus().name().equals("MAINTENANCE")).count();
        
        System.out.println("Available: " + available);
        System.out.println("Occupied: " + occupied);
        System.out.println("Reserved: " + reserved);
        System.out.println("Under Maintenance: " + maintenance);
        System.out.println("==========================");
    }
}