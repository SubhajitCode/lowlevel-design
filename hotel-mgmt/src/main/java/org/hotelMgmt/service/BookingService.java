package org.hotelMgmt.service;

import org.hotelMgmt.singleton.HotelService;
import org.hotelMgmt.models.Booking;
import org.hotelMgmt.models.Room;
import org.hotelMgmt.models.Guest;
import org.hotelMgmt.enums.BookingStatus;
import java.time.LocalDate;
import java.util.UUID;
import java.util.List;
import java.util.stream.Collectors;

public class BookingService {
    private final HotelService hotelService;

    public BookingService(HotelService hotelService) {
        this.hotelService = hotelService;
    }

    public Booking createBooking(String guestId, String roomNumber, LocalDate checkInDate, LocalDate checkOutDate) {
        Guest guest = hotelService.getGuest(guestId);
        Room room = hotelService.getRoom(roomNumber);

        if (guest == null) {
            throw new IllegalArgumentException("Guest not found");
        }

        if (room == null) {
            throw new IllegalArgumentException("Room not found");
        }

        if (!room.book()) {
            throw new IllegalStateException("Room cannot be booked");
        }

        String bookingId = "BK" + UUID.randomUUID().toString().substring(0, 8);
        Booking booking = new Booking(bookingId, guest, room, checkInDate, checkOutDate);
        booking.confirmBooking();

        hotelService.addBooking(booking);
        hotelService.notifyObservers(roomNumber, "Booked for " + checkInDate + " to " + checkOutDate);

        return booking;
    }

    public boolean cancelBooking(String bookingId) {
        Booking booking = hotelService.getBooking(bookingId);
        if (booking == null) {
            return false;
        }

        booking.cancelBooking();
        Room room = booking.getRoom();
        room.setAvailable();

        hotelService.notifyObservers(room.getRoomNumber(), "Booking cancelled - Room available");
        return true;
    }

    public boolean checkIn(String bookingId) {
        Booking booking = hotelService.getBooking(bookingId);
        if (booking == null) {
            return false;
        }

        if (!booking.getStatus().equals(BookingStatus.CONFIRMED)) {
            return false;
        }

        Room room = booking.getRoom();
        Guest guest = booking.getGuest();

        if (!room.checkIn(guest)) {
            return false;
        }

        booking.checkIn();
        hotelService.notifyObservers(room.getRoomNumber(), "Checked in by " + guest.getName());
        return true;
    }

    public boolean checkOut(String bookingId) {
        Booking booking = hotelService.getBooking(bookingId);
        if (booking == null) {
            return false;
        }

        if (!booking.getStatus().equals(BookingStatus.CHECKED_IN)) {
            return false;
        }

        Room room = booking.getRoom();
        Guest guest = booking.getGuest();

        if (!room.checkOut()) {
            return false;
        }

        booking.checkOut();
        hotelService.notifyObservers(room.getRoomNumber(), "Checked out by " + guest.getName());
        return true;
    }

    public List<Booking> getBookingsByGuest(String guestId) {
        return hotelService.getAllBookings().stream()
                .filter(booking -> booking.getGuest().getId().equals(guestId))
                .collect(Collectors.toList());
    }

    public List<Booking> getBookingsByStatus(BookingStatus status) {
        return hotelService.getAllBookings().stream()
                .filter(booking -> booking.getStatus().equals(status))
                .collect(Collectors.toList());
    }

    public List<Booking> getActiveBookings() {
        return hotelService.getAllBookings().stream()
                .filter(booking -> booking.getStatus().equals(BookingStatus.CONFIRMED) ||
                        booking.getStatus().equals(BookingStatus.CHECKED_IN))
                .collect(Collectors.toList());
    }
}