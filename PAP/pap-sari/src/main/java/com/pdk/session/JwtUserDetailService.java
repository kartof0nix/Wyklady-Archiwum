package com.pdk.session;


import com.pdk.data.user.UserRepository;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import java.util.ArrayList;
import java.util.Optional;

@Service
public class JwtUserDetailService implements UserDetailsService {

    private final UserRepository repository;
    private final PasswordEncoder encoder;

    public JwtUserDetailService(UserRepository repository) {
        this.repository = repository;
        this.encoder = passwordEncoder();
    }

    public Boolean userExists(String username) {
        return repository.findByLogin(username).isPresent();
    }
    // Method to load user details by username (email)
    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        // Fetch user from the database by email (username)
        Optional<com.pdk.data.user.User> userInfo = repository.findByLogin(username);
        
        if (userInfo.isEmpty()) {
            throw new UsernameNotFoundException("User not found with login: " + username);
        }
        
        // Convert UserInfo to UserDetails (UserInfoDetails)
        com.pdk.data.user.User user = userInfo.get();
        return new User(user.getLogin(), user.getPassword(), new ArrayList<>(
                user.getRoles().stream()
                        .map(role -> new SimpleGrantedAuthority(role.getRole()))
                        .toList()));
    }

    // Add any additional methods for registering or managing users
    public String addUser(com.pdk.data.user.User userInfo) {
        // Encrypt password before saving
        userInfo.setPassword(encoder.encode(userInfo.getPassword())); 
        repository.save(userInfo);
        
        return "User added successfully!";
    }
    public Optional<com.pdk.data.user.User> getUserByLogin(String login) {
        return repository.findByLogin(login);
    }

    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}