package pro.elevateme.springdockerdemo.service;

import org.springframework.stereotype.Service;
import pro.elevateme.springdockerdemo.model.User;
import pro.elevateme.springdockerdemo.repository.UserRepository;

import java.util.List;

@Service
public class UserService {

    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public User createUser(User user) {
        return userRepository.save(user);
    }

    public List<User> getAllUsers() {
        return userRepository.findAll();
    }
}
