package org.hotelMgmt.enums;

public enum UserRole {
    ADMIN("Administrator"),
    USER("Regular User"),
    RECEPTIONIST("Receptionist"),
    MANAGER("Manager");

    private final String displayName;

    UserRole(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}