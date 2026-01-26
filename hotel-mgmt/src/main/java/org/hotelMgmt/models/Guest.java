package org.hotelMgmt.models;

import org.hotelMgmt.observer.RoomObserver;
import java.util.ArrayList;
import java.util.List;

public class Guest implements RoomObserver {
    private String id;
    private String name;
    private String email;
    private String phoneNumber;
    private String address;
    private List<String> notifications;

    public Guest(String id, String name, String email, String phoneNumber, String address) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.phoneNumber = phoneNumber;
        this.address = address;
        this.notifications = new ArrayList<>();
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public String getEmail() { return email; }
    public String getPhoneNumber() { return phoneNumber; }
    public String getAddress() { return address; }
    public List<String> getNotifications() { return notifications; }

    public void setId(String id) { this.id = id; }
    public void setName(String name) { this.name = name; }
    public void setEmail(String email) { this.email = email; }
    public void setPhoneNumber(String phoneNumber) { this.phoneNumber = phoneNumber; }
    public void setAddress(String address) { this.address = address; }

    @Override
    public void update(String roomNumber, String status) {
        String notification = "Room " + roomNumber + " is now " + status;
        notifications.add(notification);
        System.out.println("Notification for " + name + ": " + notification);
    }

    @Override
    public String toString() {
        return "Guest{" +
                "id='" + id + '\'' +
                ", name='" + name + '\'' +
                ", email='" + email + '\'' +
                ", phoneNumber='" + phoneNumber + '\'' +
                ", address='" + address + '\'' +
                '}';
    }
}