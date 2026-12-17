package com.minibank.repository;

import com.minibank.entity.User;

import java.util.List;
import java.util.Optional;

public interface UserRepository {

    User save(User user);

    Optional<User> findById(Long id);

    Optional<User> findByPhoneNumber(String phoneNumber);

    List<User> findAll();

    boolean existsById(Long id);
}