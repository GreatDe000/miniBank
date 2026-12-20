package com.minibank.service;

import com.minibank.entity.User;
import com.minibank.exception.UserNotFoundException;
import com.minibank.repository.impl.InMemoryUserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class UserServiceTest {

    private UserService userService;

    @BeforeEach
    void setUp() {
        userService = new UserService(new InMemoryUserRepository());
    }

    @Test
    void shouldRegisterUser() {
        User user = userService.registerUser(
                "Ivan Ivanov", "+79991234567"
        );

        assertNotNull(user.getId());
        assertEquals("Ivan Ivanov", user.getFullName());
        assertEquals("+79991234567", user.getPhoneNumber());
        assertEquals(1, userService.getAllUsers().size());
    }

    @Test
    void shouldTrimUserData() {
        User user = userService.registerUser(
                "  Ivan Ivanov  ", "  +79991234567  "
        );

        assertEquals("Ivan Ivanov", user.getFullName());
        assertEquals("+79991234567", user.getPhoneNumber());
    }

    @Test
    void shouldRejectDuplicatePhoneNumber() {
        userService.registerUser("Ivan Ivanov", "+79991234567");

        assertThrows(IllegalArgumentException.class,
                () -> userService.registerUser(
                        "Petr Petrov", "+79991234567"
                ));

        assertEquals(1, userService.getAllUsers().size());
    }

    @Test
    void shouldRejectInvalidFullName() {
        assertThrows(IllegalArgumentException.class,
                () -> userService.registerUser(null, "+79991234567"));

        assertThrows(IllegalArgumentException.class,
                () -> userService.registerUser("   ", "+79991234567"));
    }

    @Test
    void shouldRejectInvalidPhoneNumber() {
        assertThrows(IllegalArgumentException.class,
                () -> userService.registerUser("Ivan Ivanov", null));

        assertThrows(IllegalArgumentException.class,
                () -> userService.registerUser("Ivan Ivanov", "123"));

        assertThrows(IllegalArgumentException.class,
                () -> userService.registerUser(
                        "Ivan Ivanov", "79991234567"
                ));
    }

    @Test
    void shouldFindUserById() {
        User user = userService.registerUser(
                "Ivan Ivanov", "+79991234567"
        );

        User found = userService.getUserById(user.getId());

        assertEquals(user.getId(), found.getId());
        assertEquals(user.getFullName(), found.getFullName());
    }

    @Test
    void shouldFindUserByPhoneNumber() {
        User user = userService.registerUser(
                "Ivan Ivanov", "+79991234567"
        );

        User found = userService.getUserByPhoneNumber("+79991234567");

        assertEquals(user.getId(), found.getId());
    }

    @Test
    void shouldThrowExceptionWhenUserNotFound() {
        assertThrows(UserNotFoundException.class,
                () -> userService.getUserById(999L));

        assertThrows(UserNotFoundException.class,
                () -> userService.getUserByPhoneNumber("+79991234567"));
    }

    @Test
    void shouldReturnAllUsers() {
        User first = userService.registerUser(
                "Ivan Ivanov", "+79991234567"
        );

        User second = userService.registerUser(
                "Petr Petrov", "+79997654321"
        );

        List<User> users = userService.getAllUsers();

        assertEquals(2, users.size());
        assertTrue(users.contains(first));
        assertTrue(users.contains(second));
    }

    @Test
    void shouldUpdateUser() {
        User user = userService.registerUser(
                "Ivan Ivanov", "+79991234567"
        );

        User updated = userService.updateUser(
                user.getId(),
                "Petr Petrov",
                "+79997654321"
        );

        assertEquals(user.getId(), updated.getId());
        assertEquals("Petr Petrov", updated.getFullName());
        assertEquals("+79997654321", updated.getPhoneNumber());
    }

    @Test
    void shouldRejectUpdateWithDuplicatePhoneNumber() {
        User first = userService.registerUser(
                "Ivan Ivanov", "+79991234567"
        );

        userService.registerUser(
                "Petr Petrov", "+79997654321"
        );

        assertThrows(IllegalArgumentException.class,
                () -> userService.updateUser(
                        first.getId(),
                        "Ivan Ivanov",
                        "+79997654321"
                ));

        assertEquals("+79991234567",
                userService.getUserById(first.getId()).getPhoneNumber());
    }
}