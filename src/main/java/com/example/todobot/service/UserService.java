package com.example.todobot.service;

import com.example.todobot.model.User;
import com.example.todobot.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserService {

    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Transactional
    public boolean registerUser(Long telegramId) {
        if (userRepository.findByTelegramId(telegramId).isPresent()) {
            return false;
        }

        User user = new User(telegramId);
        userRepository.save(user);
        return true;
    }
    @Transactional(readOnly = true)
    public User getUserByTelegramId(Long telegramId) {
        return userRepository.findByTelegramId(telegramId).orElse(null);
    }
}
