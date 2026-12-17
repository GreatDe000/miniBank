package com.minibank.service;

import com.minibank.entity.User;
import com.minibank.exception.UserNotFoundException;
import com.minibank.repository.UserRepository;

import java.util.List;
import java.util.Optional;

public class UserService {

    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public User registerUser(String fullName, String phoneNumber) {
        fullName = validateFullName(fullName);
        phoneNumber = validatePhoneNumber(phoneNumber);

        if (userRepository.findByPhoneNumber(phoneNumber).isPresent()) {
            throw new IllegalArgumentException(
                    "Phone number is already registered"
            );
        }

        User user = new User(fullName, phoneNumber);

        return userRepository.save(user);
    }

    public User getUserById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new UserNotFoundException(
                        "User not found with ID: " + id
                ));
    }

    public User getUserByPhoneNumber(String phoneNumber) {
        String validPhone = validatePhoneNumber(phoneNumber);

        return userRepository.findByPhoneNumber(validPhone)
                .orElseThrow(() -> new UserNotFoundException(
                        "User not found with phone: " + validPhone
                ));
    }

    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    public User updateUser(
            Long id,
            String fullName,
            String phoneNumber
    ) {
        User user = getUserById(id);

        fullName = validateFullName(fullName);
        phoneNumber = validatePhoneNumber(phoneNumber);

        Optional<User> existingUser =
                userRepository.findByPhoneNumber(phoneNumber);

        if (existingUser.isPresent()
                && !existingUser.get().getId().equals(id)) {
            throw new IllegalArgumentException(
                    "Phone number is already registered"
            );
        }

        user.setFullName(fullName);
        user.setPhoneNumber(phoneNumber);

        return userRepository.save(user);
    }

    private String validateFullName(String fullName) {
        if (fullName == null || fullName.isBlank()) {
            throw new IllegalArgumentException(
                    "Full name cannot be empty"
            );
        }

        return fullName.trim();
    }

    private String validatePhoneNumber(String phoneNumber) {
        if (phoneNumber == null) {
            throw new IllegalArgumentException(
                    "Phone number cannot be null"
            );
        }

        phoneNumber = phoneNumber.trim();

        if (!phoneNumber.matches("\\+[1-9][0-9]{6,14}")) {
            throw new IllegalArgumentException(
                    "Invalid phone number format"
            );
        }

        return phoneNumber;
    }
}