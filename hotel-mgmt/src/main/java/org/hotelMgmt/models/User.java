package org.hotelMgmt.models;

import org.hotelMgmt.enums.UserRole;

public class User {
    private String userId;
    private String username;
    private String password;
    private String email;
    private String fullName;
    private UserRole role;
    private boolean isActive;

    public User(String userId, String username, String password, String email, String fullName, UserRole role) {
        this.userId = userId;
        this.username = username;
        this.password = password;
        this.email = email;
        this.fullName = fullName;
        this.role = role;
        this.isActive = true;
    }

    public String getUserId() { return userId; }
    public String getUsername() { return username; }
    public String getPassword() { return password; }
    public String getEmail() { return email; }
    public String getFullName() { return fullName; }
    public UserRole getRole() { return role; }
    public boolean isActive() { return isActive; }

    public void setEmail(String email) { this.email = email; }
    public void setFullName(String fullName) { this.fullName = fullName; }
    public void setPassword(String password) { this.password = password; }
    public void setActive(boolean active) { isActive = active; }
    public void setRole(UserRole role) { this.role = role; }

    public boolean hasRole(UserRole requiredRole) {
        return this.role.equals(requiredRole);
    }

    public boolean isAdmin() {
        return this.role.equals(UserRole.ADMIN);
    }

    public boolean isStaff() {
        return this.role.equals(UserRole.ADMIN) || 
               this.role.equals(UserRole.RECEPTIONIST) || 
               this.role.equals(UserRole.MANAGER);
    }

    public boolean canManageRooms() {
        return isAdmin();
    }

    public boolean canBookRooms() {
        return true;
    }

    public boolean canManageBookings() {
        return isStaff();
    }

    public boolean canViewReports() {
        return isStaff();
    }

    @Override
    public String toString() {
        return "User{" +
                "userId='" + userId + '\'' +
                ", username='" + username + '\'' +
                ", email='" + email + '\'' +
                ", fullName='" + fullName + '\'' +
                ", role=" + role +
                ", isActive=" + isActive +
                '}';
    }
}