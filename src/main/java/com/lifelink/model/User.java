package com.lifelink.model;

import java.sql.Timestamp;

/**
 * Represents an authenticated user account (ADMIN, DONOR, or REQUESTER).
 */
public class User {
    public static final String ROLE_ADMIN = "ADMIN";
    public static final String ROLE_DONOR = "DONOR";
    public static final String ROLE_REQUESTER = "REQUESTER";

    private int userId;
    private String fullName;
    private String email;
    private String passwordHash;
    private String phone;
    private String city;
    private String role;
    private boolean active;
    private Timestamp createdAt;
    private Timestamp updatedAt;

    public User() {
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public Timestamp getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Timestamp createdAt) {
        this.createdAt = createdAt;
    }

    public Timestamp getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(Timestamp updatedAt) {
        this.updatedAt = updatedAt;
    }

    public boolean isAdmin() {
        return ROLE_ADMIN.equalsIgnoreCase(role);
    }

    public boolean isDonor() {
        return ROLE_DONOR.equalsIgnoreCase(role);
    }

    public boolean isRequester() {
        return ROLE_REQUESTER.equalsIgnoreCase(role);
    }
}
