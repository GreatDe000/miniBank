package com.minibank.entity;

import java.time.LocalDateTime;

public class User {

    private Long id;
    private String fullName;
    private String phoneNumber;
    private final LocalDateTime createdAt;

    public User(String fullName, String phoneNumber) {
        this(fullName, phoneNumber, LocalDateTime.now());
    }

    public User(
            String fullName,
            String phoneNumber,
            LocalDateTime createdAt
    ) {
        this.fullName = fullName;
        this.phoneNumber = phoneNumber;
        this.createdAt = createdAt;
    }

    public Long getId() {
        return id;
    }

    public void assignId(Long id) {
        if (this.id != null) {
            throw new IllegalStateException("ID is already assigned");
        }

        if (id == null || id <= 0) {
            throw new IllegalArgumentException("Invalid ID");
        }

        this.id = id;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }

        if (o == null || getClass() != o.getClass()) {
            return false;
        }

        User user = (User) o;

        return id != null && id.equals(user.id);
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }

    @Override
    public String toString() {
        return "User{" +
                "id=" + id +
                ", fullName='" + fullName + '\'' +
                ", phoneNumber='" + phoneNumber + '\'' +
                ", createdAt=" + createdAt +
                '}';
    }
}