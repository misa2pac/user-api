package com.misael.userapi.test;

import com.misael.userapi.model.User;
import com.misael.userapi.service.UserService;
import org.junit.jupiter.api.Test;

import static org.hibernate.validator.internal.util.Contracts.assertNotNull;
import static org.junit.jupiter.api.Assertions.*;

public class UserServiceTest {

    private final UserService userService = new UserService();

    @Test
    void shouldCreateUserSuccessfully() {
        User user = new User();
        user.setEmail("test@mail.com");
        user.setName("Test User");
        user.setPhone("+1 55 123 456 78");
        user.setPassword("123456");
        user.setTaxId("ABCD990101AAA");

        User createdUser = userService.createUser(user);

        assertNotNull(createdUser);
        assertNotNull(createdUser.getId());
        assertEquals("test@mail.com", createdUser.getEmail());
        assertNotNull(createdUser.getCreatedAt());
    }

    @Test
    void shouldFailWhenTaxIdIsInvalid() {
        User user = new User();
        user.setEmail("test@mail.com");
        user.setName("Test User");
        user.setPhone("+1 55 123 456 78");
        user.setPassword("123456");
        user.setTaxId("INVALID");

        assertThrows(IllegalArgumentException.class, () -> userService.createUser(user));
    }

    @Test
    void shouldFailWhenPhoneIsInvalid() {
        User user = new User();
        user.setEmail("test@mail.com");
        user.setName("Test User");
        user.setPhone("123");
        user.setPassword("123456");
        user.setTaxId("ABCD990101AAB");

        assertThrows(IllegalArgumentException.class, () -> userService.createUser(user));
    }

    @Test
    void shouldFailWhenTaxIdIsDuplicated() {
        User user1 = new User();
        user1.setEmail("one@mail.com");
        user1.setName("User One");
        user1.setPhone("+1 55 123 456 78");
        user1.setPassword("123456");
        user1.setTaxId("ABCD990101AAC");

        User user2 = new User();
        user2.setEmail("two@mail.com");
        user2.setName("User Two");
        user2.setPhone("+1 55 999 888 77");
        user2.setPassword("123456");
        user2.setTaxId("ABCD990101AAC");

        userService.createUser(user1);

        assertThrows(IllegalArgumentException.class, () -> userService.createUser(user2));
    }

    @Test
    void shouldLoginSuccessfully() {
        User user = new User();
        user.setEmail("login@mail.com");
        user.setName("Login User");
        user.setPhone("+1 55 123 456 78");
        user.setPassword("123456");
        user.setTaxId("ABCD990101AAD");

        userService.createUser(user);

        User loggedUser = userService.login("ABCD990101AAD", "123456");

        assertNotNull(loggedUser);
        assertEquals("login@mail.com", loggedUser.getEmail());
    }

    @Test
    void shouldFailLoginWhenCredentialsAreInvalid() {
        User user = new User();
        user.setEmail("loginfail@mail.com");
        user.setName("Login Fail");
        user.setPhone("+1 55 123 456 78");
        user.setPassword("123456");
        user.setTaxId("ABCD990101AAE");

        userService.createUser(user);

        assertThrows(IllegalArgumentException.class, () ->
                userService.login("ABCD990101AAE", "wrongpassword"));
    }
}