package com.clothingexchange.backend.service;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;


import com.clothingexchange.backend.model.User;
import com.clothingexchange.backend.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final BCryptPasswordEncoder passwordEncoder;

    // costruttore
    @Autowired
    public AuthService(UserRepository userRepository) {
        this.userRepository = userRepository;
        this.passwordEncoder = new BCryptPasswordEncoder();
    }

    // registra un nuovo utente
    public boolean register(String username, String password, String role, String displayName) {
        if (userRepository.existsByUsername(username)) {
            return false;
        }

        User newUser = new User(
                username,
                passwordEncoder.encode(password),
                role != null ? role : "USER",
                displayName != null ? displayName : username
        );

        userRepository.save(newUser);
        return true;
    }

    // login
    public boolean login(String username, String password) {
        if (username == null || password == null || username.isBlank() || password.isBlank()) {
            return false;
        }
        try {
            Optional<User> userOpt = userRepository.findByUsername(username);
            if (userOpt.isPresent()) {
                User user = userOpt.get();
                return passwordEncoder.matches(password, user.getPassword());
            }
            return false;
        } catch (IllegalArgumentException e) {
            // BCrypt.matches solleva se rawPassword è null o non valida
            return false;
        }
    }



    // ottieni informazioni utente
    public Optional<User> getUserInfo(String username) {
        return userRepository.findByUsername(username);
    }


}
