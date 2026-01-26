package org.hotelMgmt.service;

import org.hotelMgmt.singleton.HotelService;
import org.hotelMgmt.models.User;
import org.hotelMgmt.models.Room;
import org.hotelMgmt.enums.RoomType;
import org.hotelMgmt.enums.UserRole;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class AdminService {
    private final HotelService hotelService;
    private final RoomService roomService;
    private final Map<String, User> users;

    public AdminService(HotelService hotelService, RoomService roomService) {
        this.hotelService = hotelService;
        this.roomService = roomService;
        this.users = new ConcurrentHashMap<>();
        initializeDefaultAdmin();
    }

    private void initializeDefaultAdmin() {
        User admin = new User("ADM001", "admin", "admin123", "admin@hotel.com", "System Administrator", UserRole.ADMIN);
        users.put(admin.getUserId(), admin);
    }

    public boolean validateAdminAccess(User user) {
        return user != null && user.canManageRooms();
    }

    public Room addRoom(User adminUser, String roomNumber, RoomType roomType, int floorNumber) {
        if (!validateAdminAccess(adminUser)) {
            throw new SecurityException("Admin access required to add rooms");
        }
        
        Room room = roomService.addRoom(roomNumber, roomType, floorNumber);
        hotelService.notifyObservers(roomNumber, "Room added by admin: " + adminUser.getFullName());
        return room;
    }

    public boolean removeRoom(User adminUser, String roomNumber) {
        if (!validateAdminAccess(adminUser)) {
            throw new SecurityException("Admin access required to remove rooms");
        }
        
        boolean removed = roomService.removeRoom(roomNumber);
        if (removed) {
            hotelService.notifyObservers(roomNumber, "Room removed by admin: " + adminUser.getFullName());
        }
        return removed;
    }

    public boolean updateRoomPrice(User adminUser, String roomNumber, double newPrice) {
        if (!validateAdminAccess(adminUser)) {
            throw new SecurityException("Admin access required to update room prices");
        }
        
        boolean updated = roomService.updateRoomPrice(roomNumber, newPrice);
        if (updated) {
            hotelService.notifyObservers(roomNumber, "Price updated by admin: " + adminUser.getFullName());
        }
        return updated;
    }

    public boolean putRoomUnderMaintenance(User adminUser, String roomNumber) {
        if (!validateAdminAccess(adminUser)) {
            throw new SecurityException("Admin access required for maintenance operations");
        }
        
        boolean success = roomService.putRoomUnderMaintenance(roomNumber);
        if (success) {
            hotelService.notifyObservers(roomNumber, "Room under maintenance by admin: " + adminUser.getFullName());
        }
        return success;
    }

    public boolean makeRoomAvailable(User adminUser, String roomNumber) {
        if (!validateAdminAccess(adminUser)) {
            throw new SecurityException("Admin access required to make rooms available");
        }
        
        boolean success = roomService.makeRoomAvailable(roomNumber);
        if (success) {
            hotelService.notifyObservers(roomNumber, "Room made available by admin: " + adminUser.getFullName());
        }
        return success;
    }

    public User addUser(User adminUser, String userId, String username, String password, String email, String fullName, UserRole role) {
        if (!validateAdminAccess(adminUser)) {
            throw new SecurityException("Admin access required to add users");
        }
        
        User newUser = new User(userId, username, password, email, fullName, role);
        users.put(userId, newUser);
        return newUser;
    }

    public boolean removeUser(User adminUser, String userId) {
        if (!validateAdminAccess(adminUser)) {
            throw new SecurityException("Admin access required to remove users");
        }
        
        User userToRemove = users.get(userId);
        if (userToRemove != null && userToRemove.isAdmin()) {
            throw new SecurityException("Cannot remove admin users");
        }
        
        return users.remove(userId) != null;
    }

    public boolean updateUserRole(User adminUser, String userId, UserRole newRole) {
        if (!validateAdminAccess(adminUser)) {
            throw new SecurityException("Admin access required to update user roles");
        }
        
        User user = users.get(userId);
        if (user != null) {
            if (user.isAdmin()) {
                throw new SecurityException("Cannot modify admin user roles");
            }
            user.setRole(newRole);
            return true;
        }
        return false;
    }

    public User getUser(String userId) {
        return users.get(userId);
    }

    public List<User> getAllUsers() {
        return List.copyOf(users.values());
    }

    public List<User> getUsersByRole(UserRole role) {
        return users.values().stream()
                .filter(user -> user.hasRole(role))
                .toList();
    }

    public String getAdminReport() {
        StringBuilder report = new StringBuilder();
        report.append("=== Admin System Report ===\n");
        report.append("Total Users: ").append(users.size()).append("\n");
        report.append("Admin Users: ").append(getUsersByRole(UserRole.ADMIN).size()).append("\n");
        report.append("Regular Users: ").append(getUsersByRole(UserRole.USER).size()).append("\n");
        report.append("Receptionists: ").append(getUsersByRole(UserRole.RECEPTIONIST).size()).append("\n");
        report.append("Managers: ").append(getUsersByRole(UserRole.MANAGER).size()).append("\n");
        report.append("=========================\n");
        return report.toString();
    }

    public void performAdminTasks(User adminUser) {
        if (!validateAdminAccess(adminUser)) {
            System.out.println("Access denied: Admin privileges required");
            return;
        }

        System.out.println("Admin " + adminUser.getFullName() + " performing administrative tasks...");
        
        System.out.println("Available admin operations:");
        System.out.println("1. Add Room");
        System.out.println("2. Remove Room");
        System.out.println("3. Update Room Price");
        System.out.println("4. Set Room Maintenance");
        System.out.println("5. Make Room Available");
        System.out.println("6. Add User");
        System.out.println("7. View Reports");
        System.out.println("8. List All Rooms");
        System.out.println("9. List All Users");
    }
}