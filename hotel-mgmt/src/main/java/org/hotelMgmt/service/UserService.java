package org.hotelMgmt.service;

import org.hotelMgmt.singleton.HotelService;
import org.hotelMgmt.models.User;
import org.hotelMgmt.models.Booking;
import org.hotelMgmt.models.Guest;
import org.hotelMgmt.models.Payment;
import org.hotelMgmt.models.Room;
import org.hotelMgmt.enums.BookingStatus;
import org.hotelMgmt.enums.PaymentMethod;
import org.hotelMgmt.enums.RoomStatus;
import java.time.LocalDate;
import java.util.List;

public class UserService {
    private final HotelService hotelService;
    private final BookingService bookingService;
    private final PaymentService paymentService;

    public UserService(HotelService hotelService, BookingService bookingService, PaymentService paymentService) {
        this.hotelService = hotelService;
        this.bookingService = bookingService;
        this.paymentService = paymentService;
    }

    public boolean validateUserAccess(User user) {
        return user != null && user.canBookRooms();
    }

    public Booking searchAvailableRooms(User user, RoomStatus status, String roomType, int floorNumber) {
        if (!validateUserAccess(user)) {
            throw new SecurityException("User access required to search rooms");
        }

        List<org.hotelMgmt.models.Room> availableRooms = hotelService.getAvailableRooms();
        
        System.out.println("=== Available Rooms for " + user.getFullName() + " ===");
        for (org.hotelMgmt.models.Room room : availableRooms) {
            System.out.println(room);
        }
        System.out.println("===========================");

        return null;
    }

    public Booking createBooking(User user, String guestId, String roomNumber, LocalDate checkInDate, LocalDate checkOutDate) {
        if (!validateUserAccess(user)) {
            throw new SecurityException("User access required to create bookings");
        }

        Guest guest = hotelService.getGuest(guestId);
        if (guest == null) {
            throw new IllegalArgumentException("Guest not found. Please register guest first.");
        }

        Room room = hotelService.getRoom(roomNumber);
        if (room == null || !room.getStatus().name().equals("AVAILABLE")) {
            throw new IllegalStateException("Room is not available for booking");
        }

        try {
            Booking booking = bookingService.createBooking(guestId, roomNumber, checkInDate, checkOutDate);
            System.out.println("Booking created successfully for " + user.getFullName() + ": " + booking);
            return booking;
        } catch (Exception e) {
            throw new RuntimeException("Booking failed: " + e.getMessage());
        }
    }

    public boolean cancelBooking(User user, String bookingId) {
        if (!validateUserAccess(user)) {
            throw new SecurityException("User access required to cancel bookings");
        }

        Booking booking = hotelService.getBooking(bookingId);
        if (booking == null) {
            return false;
        }

        if (!booking.getGuest().getId().equals(user.getUserId())) {
            throw new SecurityException("Users can only cancel their own bookings");
        }

        boolean cancelled = bookingService.cancelBooking(bookingId);
        if (cancelled) {
            System.out.println("Booking cancelled successfully by " + user.getFullName() + ": " + bookingId);
        }
        return cancelled;
    }

    public Payment makePayment(User user, String bookingId, PaymentMethod paymentMethod) {
        if (!validateUserAccess(user)) {
            throw new SecurityException("User access required to make payments");
        }

        Booking booking = hotelService.getBooking(bookingId);
        if (booking == null) {
            throw new IllegalArgumentException("Booking not found");
        }

        if (!user.getUserId().equals(booking.getGuest().getId())) {
            throw new SecurityException("Users can only pay for their own bookings");
        }

        try {
            Payment payment = paymentService.createPayment(bookingId, paymentMethod);
            System.out.println("Payment processed successfully by " + user.getFullName() + ": " + payment);
            return payment;
        } catch (Exception e) {
            throw new RuntimeException("Payment failed: " + e.getMessage());
        }
    }

    public List<Booking> viewMyBookings(User user) {
        if (!validateUserAccess(user)) {
            throw new SecurityException("User access required to view bookings");
        }

        return hotelService.getAllBookings().stream()
                .filter(booking -> booking.getGuest().getId().equals(user.getUserId()))
                .toList();
    }

    public List<Payment> viewMyPayments(User user) {
        if (!validateUserAccess(user)) {
            throw new SecurityException("User access required to view payments");
        }

        return hotelService.getAllBookings().stream()
                .filter(booking -> booking.getGuest().getId().equals(user.getUserId()))
                .flatMap(booking -> paymentService.getPaymentsByBooking(booking.getBookingId()).stream())
                .toList();
    }

    public Guest registerGuest(User user, String guestId, String name, String email, String phone, String address) {
        if (!validateUserAccess(user)) {
            throw new SecurityException("User access required to register guests");
        }

        Guest guest = new Guest(guestId, name, email, phone, address);
        hotelService.addGuest(guest);
        hotelService.addObserver(guest);
        
        System.out.println("Guest registered successfully by " + user.getFullName() + ": " + guest);
        return guest;
    }

    public void performUserTasks(User user) {
        if (!validateUserAccess(user)) {
            System.out.println("Access denied: User privileges required");
            return;
        }

        System.out.println("User " + user.getFullName() + " performing user operations...");
        
        System.out.println("Available user operations:");
        System.out.println("1. Search Available Rooms");
        System.out.println("2. Register Guest");
        System.out.println("3. Create Booking");
        System.out.println("4. Cancel Booking");
        System.out.println("5. Make Payment");
        System.out.println("6. View My Bookings");
        System.out.println("7. View My Payments");
        System.out.println("8. Room Availability Report");
    }

    public String getUserReport(User user) {
        if (!validateUserAccess(user)) {
            return "Access denied: User privileges required";
        }

        StringBuilder report = new StringBuilder();
        report.append("=== User Report for ").append(user.getFullName()).append(" ===\n");
        report.append("User ID: ").append(user.getUserId()).append("\n");
        report.append("Email: ").append(user.getEmail()).append("\n");
        report.append("Role: ").append(user.getRole().getDisplayName()).append("\n");
        
        List<Booking> userBookings = viewMyBookings(user);
        report.append("Total Bookings: ").append(userBookings.size()).append("\n");
        
        List<Payment> userPayments = viewMyPayments(user);
        double totalSpent = userPayments.stream()
                .filter(Payment::isCompleted)
                .mapToDouble(Payment::getAmount)
                .sum();
        report.append("Total Amount Spent: $").append(totalSpent).append("\n");
        report.append("===============================\n");
        return report.toString();
    }
}