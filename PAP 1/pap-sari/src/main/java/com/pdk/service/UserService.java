package com.pdk.service;

import com.pdk.data.user.User;
import com.pdk.data.user.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class UserService {

    @Autowired
    private UserRepository userRepository;

    private BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    // Logowanie użytkownika
    public boolean login(String login, String password) {
        // Znajdź użytkownika po loginie
        Optional<User> optionalUser = userRepository.findByLogin(login);
        if (optionalUser.isPresent()) {
            System.out.println("User found");
            User user = optionalUser.get();
            System.out.println(password);
            // Porównaj hasło z bazą danych (przy założeniu, że hasła są haszowane)
            return passwordEncoder.matches(password, user.getPassword());
        }
        return false; // Jeśli użytkownik nie istnieje, zwróci false
    }

    // Możliwość rejestracji użytkownika z haszowaniem hasła
    public void register(String login, String password) {
        System.out.println("Starting add user process");
        String hashedPassword = passwordEncoder.encode(password);
        User newUser = new User(login, hashedPassword);
        userRepository.save(newUser);
        System.out.println("Name added " + login);
        System.out.println("Pass added " + password);
        System.out.println("Hash added " + hashedPassword);
    }
}