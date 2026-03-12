package com.misael.userapi.repository;

import com.misael.userapi.model.User;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class UserRepository {

    private List<User> users;

    public UserRepository() {

        users = new ArrayList<>();

        User user1 = new User();
        user1.setId(UUID.randomUUID());
        user1.setEmail("user1@mail.com");
        user1.setName("user1");

        User user2 = new User();
        user2.setId(UUID.randomUUID());
        user2.setEmail("user2@mail.com");
        user2.setName("user2");

        User user3 = new User();
        user3.setId(UUID.randomUUID());
        user3.setEmail("user3@mail.com");
        user3.setName("user3");

        users.add(user1);
        users.add(user2);
        users.add(user3);
    }

    public List<User> getAllUsers() {
        return users;
    }

    public User findById(UUID id) {

        for (User user : users) {

            if (user.getId().equals(id)) {
                return user;
            }

        }

        return null;
    }

    public void save(User user) {
        users.add(user);
    }

    public void delete(UUID id) {

        users.removeIf(user -> user.getId().equals(id));

    }

}