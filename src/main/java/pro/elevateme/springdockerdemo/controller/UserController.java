package pro.elevateme.springdockerdemo.controller;

import org.springframework.web.bind.annotation.*;
import pro.elevateme.springdockerdemo.model.User;
import pro.elevateme.springdockerdemo.service.UserService;

import java.util.List;

@RestController
@RequestMapping("/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping
    public User createUser(@RequestBody User user) {
        return userService.createUser(user);
    }

    @GetMapping
    public List<User> getAllUsers() {
        return userService.getAllUsers();
    }
}
