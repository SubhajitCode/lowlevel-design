package org.hotelMgmt;

import org.hotelMgmt.singleton.HotelService;
import org.hotelMgmt.service.BookingService;
import org.hotelMgmt.service.RoomService;
import org.hotelMgmt.service.PaymentService;
import org.hotelMgmt.service.AdminService;
import org.hotelMgmt.service.UserService;
import org.hotelMgmt.models.User;
import org.hotelMgmt.models.Guest;
import org.hotelMgmt.models.Booking;
import org.hotelMgmt.models.Payment;
import org.hotelMgmt.models.Room;
import org.hotelMgmt.enums.RoomType;
import org.hotelMgmt.enums.PaymentMethod;
import org.hotelMgmt.enums.UserRole;
import java.time.LocalDate;

public class Main {
    public static void main(String[] args) {
        System.out.println("=== Hotel Management System with Admin/User Roles Demo ===");
        
        HotelService hotelService = HotelService.getInstance("Grand Hotel", 3);
        RoomService roomService = new RoomService(hotelService);
        BookingService bookingService = new BookingService(hotelService);
        PaymentService paymentService = new PaymentService(hotelService);
        AdminService adminService = new AdminService(hotelService, roomService);
        UserService userService = new UserService(hotelService, bookingService, paymentService);
        
        setupHotel(hotelService, roomService);
        
        User admin = adminService.getUser("ADM001");
        User regularUser = new User("USR001", "johnuser", "pass123", 
                "john@example.com", "John User", UserRole.USER);
        
        demonstrateRoleBasedSystem(admin, regularUser, adminService, userService, hotelService, roomService);
    }
    
    private static void setupHotel(HotelService hotelService, RoomService roomService) {
        System.out.println("\n--- Setting up Hotel ---");
        
        roomService.addRoom("101", RoomType.SINGLE, 1);
        roomService.addRoom("102", RoomType.SINGLE, 1);
        roomService.addRoom("201", RoomType.DOUBLE, 2);
        roomService.addRoom("202", RoomType.DOUBLE, 2);
        roomService.addRoom("301", RoomType.DELUXE, 3);
        roomService.addRoom("302", RoomType.SUITE, 3);
        
        System.out.println("Added 6 rooms to the hotel");
    }
    
    private static void demonstrateRoleBasedSystem(User admin, User regularUser, AdminService adminService, 
                                            UserService userService, HotelService hotelService, RoomService roomService) {
        System.out.println("\n=== Demonstrating Role-Based Access Control ===");
        
        System.out.println("1. Admin Operations:");
        demonstrateAdminOperations(admin, adminService, roomService);
        
        System.out.println("\n2. User Operations:");
        demonstrateUserOperations(regularUser, userService, hotelService);
    }
    
    private static void demonstrateAdminOperations(User admin, AdminService adminService, RoomService roomService) {
        System.out.println("Admin " + admin.getFullName() + " performing room management tasks...");
        
        Room newRoom = adminService.addRoom(admin, "401", RoomType.SINGLE, 4);
        System.out.println("✓ Admin added room: " + newRoom);
        
        boolean updatedPrice = adminService.updateRoomPrice(admin, "101", 75.0);
        System.out.println("✓ Admin updated room price: " + (updatedPrice ? "Success" : "Failed"));
        
        User newUser = adminService.addUser(admin, "USR002", "newuser", "newpass", 
                "newuser@example.com", "New User", UserRole.RECEPTIONIST);
        System.out.println("✓ Admin added user: " + newUser);
        
        System.out.println("\nAdmin Report:");
        System.out.println(adminService.getAdminReport());
    }
    
    private static void demonstrateUserOperations(User regularUser, UserService userService, HotelService hotelService) {
        System.out.println("User " + regularUser.getFullName() + " performing booking operations...");
        
        Guest guest = userService.registerGuest(regularUser, "G001", "Test Guest", 
                "guest@email.com", "1234567890", "123 Guest St");
        System.out.println("✓ User registered guest: " + guest);
        
        LocalDate checkIn = LocalDate.now().plusDays(1);
        LocalDate checkOut = checkIn.plusDays(3);
        Booking booking = userService.createBooking(regularUser, "G001", "102", checkIn, checkOut);
        System.out.println("✓ User created booking: " + booking);
        
        try {
            Payment payment = userService.makePayment(regularUser, booking.getBookingId(), PaymentMethod.CREDIT_CARD);
            System.out.println("✓ User made payment: " + payment);
        } catch (SecurityException e) {
            System.out.println("✗ Payment failed: " + e.getMessage());
        }
        
        System.out.println("\nUser Bookings:");
        userService.viewMyBookings(regularUser).forEach(System.out::println);
        
        System.out.println("\nUser Report:");
        System.out.println(userService.getUserReport(regularUser));
    }
}