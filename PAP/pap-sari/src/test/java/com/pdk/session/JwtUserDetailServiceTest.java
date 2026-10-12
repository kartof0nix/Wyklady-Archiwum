package com.pdk.session;

import com.pdk.data.user.User;
import com.pdk.data.user.UserRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class JwtUserDetailServiceTest {

    @Mock
    private UserRepository repository;

    @InjectMocks
    private JwtUserDetailService service;

    @Test
    @DisplayName("loadUserByUsername returns UserDetails when the user exists")
    void testLoadUserByUsernameExists() {
        
        User storedUser = new User("user@example.com", "encoded-password");
        storedUser.addRole("USER");
        when(repository.findByLogin("user@example.com")).thenReturn(Optional.of(storedUser));
        
        UserDetails userDetails = service.loadUserByUsername("user@example.com");
        assertEquals("user@example.com", userDetails.getUsername());
        assertEquals("encoded-password", userDetails.getPassword());
        assertTrue(userDetails.getAuthorities().stream()
                .anyMatch(authority -> authority.getAuthority().equals("USER")));
    }

    @Test
    @DisplayName("loadUserByUsername throws UsernameNotFoundException when user is missing")
    void testLoadUserByUsernameNotFound() {
        when(repository.findByLogin("missing@example.com")).thenReturn(Optional.empty());

        assertThrows(UsernameNotFoundException.class,
                () -> service.loadUserByUsername("missing@example.com"));
    }

    @Test
    @DisplayName("addUser encodes the password before saving")
    void testAddUserEncodesPassword() {
        User newUser = new User("new@example.com", "plain-password");
        when(repository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        String result = service.addUser(newUser);

        assertEquals("User added successfully!", result);
        assertNotEquals("plain-password", newUser.getPassword());
        assertTrue(newUser.getPassword().startsWith("$2a$")
                || newUser.getPassword().startsWith("$2b$")
                || newUser.getPassword().startsWith("$2y$"));
        verify(repository).save(newUser);
    }
}
