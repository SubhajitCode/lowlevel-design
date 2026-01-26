package org.hotelMgmt.models;

import org.hotelMgmt.enums.UserRole;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import static org.junit.jupiter.api.Assertions.*;

class UserTest {
    private User admin;
    private User regularUser;
    private User receptionist;

    @BeforeEach
    void setUp() {
        admin = new User("ADM001", "admin", "admin123", "admin@hotel.com", "Admin User", UserRole.ADMIN);
        regularUser = new User("USR001", "user", "user123", "user@hotel.com", "Regular User", UserRole.USER);
        receptionist = new User("RCP001", "reception", "rec123", "rec@hotel.com", "Receptionist", UserRole.RECEPTIONIST);
    }

    @Test
    void testUserCreation() {
        assertEquals("ADM001", admin.getUserId());
        assertEquals("admin", admin.getUsername());
        assertEquals("admin@hotel.com", admin.getEmail());
        assertEquals("Admin User", admin.getFullName());
        assertEquals(UserRole.ADMIN, admin.getRole());
        assertTrue(admin.isActive());
    }

    @Test
    void testRoleChecking() {
        assertTrue(admin.hasRole(UserRole.ADMIN));
        assertFalse(admin.hasRole(UserRole.USER));
        assertTrue(regularUser.hasRole(UserRole.USER));
        assertFalse(regularUser.hasRole(UserRole.ADMIN));
        assertTrue(receptionist.hasRole(UserRole.RECEPTIONIST));
    }

    @Test
    void testAdminPrivileges() {
        assertTrue(admin.isAdmin());
        assertTrue(admin.isStaff());
        assertTrue(admin.canManageRooms());
        assertTrue(admin.canBookRooms());
        assertTrue(admin.canManageBookings());
        assertTrue(admin.canViewReports());
    }

    @Test
    void testRegularUserPrivileges() {
        assertFalse(regularUser.isAdmin());
        assertFalse(regularUser.isStaff());
        assertFalse(regularUser.canManageRooms());
        assertTrue(regularUser.canBookRooms());
        assertFalse(regularUser.canManageBookings());
        assertFalse(regularUser.canViewReports());
    }

    @Test
    void testReceptionistPrivileges() {
        assertFalse(receptionist.isAdmin());
        assertTrue(receptionist.isStaff());
        assertFalse(receptionist.canManageRooms());
        assertTrue(receptionist.canBookRooms());
        assertTrue(receptionist.canManageBookings());
        assertTrue(receptionist.canViewReports());
    }

    @Test
    void testSetRole() {
        regularUser.setRole(UserRole.MANAGER);
        assertEquals(UserRole.MANAGER, regularUser.getRole());
        assertTrue(regularUser.isStaff());
    }

    @Test
    void testToString() {
        String userString = regularUser.toString();
        assertTrue(userString.contains("USR001"));
        assertTrue(userString.contains("user"));
        assertTrue(userString.contains("Regular User"));
        assertTrue(userString.contains("USER"));
    }
}