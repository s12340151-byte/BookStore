package com.mycompany.bookstore.model;

import java.sql.Timestamp;

public class UserAccount {
    public final long userId;
    public final String fullName;
    public final String email;
    private final String phone;
    private final String role;
    private final boolean active;
    private final Timestamp createdAt;

    public UserAccount(long userId, String fullName, String email,
                       String phone, String role, boolean active,
                       Timestamp createdAt) {
        this.userId = userId;
        this.fullName = fullName;
        this.email = email;
        this.phone = phone;
        this.role = role;
        this.active = active;
        this.createdAt = createdAt;
    }

    public long getUserId()       { return userId; }
    public String getFullName()   { return fullName; }
    public String getEmail()      { return email; }
    public String getPhone()      { return phone; }
    public String getRole()       { return role; }
    public boolean isActive()     { return active; }
    public Timestamp getCreatedAt(){ return createdAt; }

    @Override
    public String toString() {
        return "UserAccount{" +
                "userId=" + userId +
                ", fullName='" + fullName + '\'' +
                ", email='" + email + '\'' +
                ", phone='" + phone + '\'' +
                ", role='" + role + '\'' +
                ", active=" + active +
                ", createdAt=" + createdAt +
                '}';
    }
}
