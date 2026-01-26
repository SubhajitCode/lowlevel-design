package org.hotelMgmt.service;

import org.hotelMgmt.singleton.HotelService;
import org.hotelMgmt.service.RoomService;
import org.hotelMgmt.models.User;
import org.hotelMgmt.models.Room;
import org.hotelMgmt.enums.RoomType;
import org.hotelMgmt.enums.UserRole;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import static org.junit.jupiter.api.Assertions.*;

class AdminServiceTest {
    private HotelService hotelService;
    private RoomService roomService;
    private AdminService adminService;
    private User admin;
    private User regularUser;

    @BeforeEach
    void setUp() {
        hotelService = HotelService.getInstance();
        roomService = new RoomService(hotelService);
        adminService = new AdminService(hotelService, roomService);
        admin = adminService.getUser("ADM001");
        regularUser = new User("USR001", "user", "pass123", "user@email.com", "Regular User", UserRole.USER);
    }

    @Test
    void testValidateAdminAccess() {
        assertTrue(adminService.validateAdminAccess(admin));
        assertFalse(adminService.validateAdminAccess(regularUser));
        assertFalse(adminService.validateAdminAccess(null));
    }

    @Test
    void testAddRoom() {
        Room room = adminService.addRoom(admin, "401", RoomType.SINGLE, 4);
        
        assertNotNull(room);
        assertEquals("401", room.getRoomNumber());
        assertEquals(RoomType.SINGLE, room.getRoomType());
        assertEquals(4, room.getFloorNumber());
    }

    @Test
    void testAddRoomUnauthorized() {
        assertThrows(SecurityException.class, () -> {
            adminService.addRoom(regularUser, "401", RoomType.SINGLE, 4);
        });
    }

    @Test
    void testRemoveRoom() {
        roomService.addRoom("401", RoomType.SINGLE, 4);
        int initialCount = roomService.getRoomsByFloor(4).size();
        
        assertTrue(adminService.removeRoom(admin, "401"));
        assertEquals(initialCount - 1, roomService.getRoomsByFloor(4).size());
    }

    @Test
    void testUpdateRoomPrice() {
        roomService.addRoom("401", RoomType.SINGLE, 4);
        
        assertTrue(adminService.updateRoomPrice(admin, "401", 75.0));
        assertEquals(75.0, hotelService.getRoom("401").getPrice());
    }

    @Test
    void testUpdateRoomPriceUnauthorized() {
        assertThrows(SecurityException.class, () -> {
            adminService.updateRoomPrice(regularUser, "401", 75.0);
        });
    }

    @Test
    void testAddUser() {
        User newUser = adminService.addUser(admin, "USR002", "newuser", "newpass", 
                "newuser@email.com", "New User", UserRole.RECEPTIONIST);
        
        assertNotNull(newUser);
        assertEquals("USR002", newUser.getUserId());
        assertEquals(UserRole.RECEPTIONIST, newUser.getRole());
    }

    @Test
    void testAddUserUnauthorized() {
        assertThrows(SecurityException.class, () -> {
            adminService.addUser(regularUser, "USR002", "newuser", "newpass", 
                    "newuser@email.com", "New User", UserRole.RECEPTIONIST);
        });
    }

    @Test
    void testUpdateUserRole() {
        User user = adminService.addUser(admin, "USR003", "testuser", "testpass", 
                "test@email.com", "Test User", UserRole.USER);
        
        assertTrue(adminService.updateUserRole(admin, "USR003", UserRole.MANAGER));
        assertEquals(UserRole.MANAGER, user.getRole());
    }

    @Test
    void testGetUsersByRole() {
        adminService.addUser(admin, "USR004", "user1", "pass1", "user1@email.com", "User One", UserRole.USER);
        adminService.addUser(admin, "USR005", "user2", "pass2", "user2@email.com", "User Two", UserRole.USER);
        adminService.addUser(admin, "RCP001", "receptionist", "recep123", "recep@email.com", "Receptionist", UserRole.RECEPTIONIST);
        
        assertEquals(2, adminService.getUsersByRole(UserRole.USER).size());
        assertEquals(1, adminService.getUsersByRole(UserRole.RECEPTIONIST).size());
        assertEquals(1, adminService.getUsersByRole(UserRole.ADMIN).size());
    }

    @Test
    void testAdminReport() {
        String report = adminService.getAdminReport();
        
        assertNotNull(report);
        assertTrue(report.contains("Admin System Report"));
        assertTrue(report.contains("Total Users:"));
        assertTrue(report.contains("Admin Users:"));
    }
}