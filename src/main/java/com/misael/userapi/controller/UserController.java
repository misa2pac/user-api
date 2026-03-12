package com.misael.userapi.controller;

import com.misael.userapi.model.User;
import com.misael.userapi.service.UserService;
import org.springframework.web.bind.annotation.*;
import com.misael.userapi.dto.LoginRequest;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/users")
public class UserController {
    private final UserService userService;

    public UserController() {
        this.userService = new UserService();
    }

    @PostMapping("/login")
    public User login(@RequestBody LoginRequest request){
        return userService.login(request.getTaxId(), request.getPassword());
    }

    @GetMapping
    public List<User> getUsers(@RequestParam(required = false) String sortedBy, @RequestParam(required = false) String filter){
        return userService.getAllUsers(sortedBy,filter);
    }

    @GetMapping("/{id}")
    public User getUser(@PathVariable UUID id){
        return userService.getUserById(id);
    }

    @PostMapping
    public User createUser(@RequestBody User user){
        return userService.createUser(user);
    }

    @DeleteMapping("/{id}")
    public void deleteUser(@PathVariable UUID id){
        userService.deleteUser(id);
    }

    @PatchMapping("/{id}")
    public User updateUser(@PathVariable UUID id, @RequestBody User updatedUser){
        return userService.updateUser(id, updatedUser);
    }

}
