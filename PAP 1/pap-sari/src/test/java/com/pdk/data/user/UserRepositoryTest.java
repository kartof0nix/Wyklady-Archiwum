package com.pdk.data.user;

import com.pdk.data.CZ.CzRouteRepository;
import com.pdk.data.PKP.PkpRouteRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class UserRepositoryTest {

    @MockitoBean
    private PkpRouteRepository pkpRouteRepository;

    @MockitoBean
    private CzRouteRepository czRouteRepository;

    @Autowired
    private UserRepository userRepository;

    @Test
    @DisplayName("Create User")
    void testCreateUser() {
        User user = new User("testuser", "pass123");
        userRepository.save(user);

        assertTrue(user.getUid() > 0, "UID powinien być wygenerowany");

        Optional<User> found = userRepository.findById(user.getUid());

        assertTrue(found.isPresent(), "Użytkownik powinien istnieć w repozytorium");
        assertEquals("testuser", found.get().getLogin());
    }

    @Test
    @DisplayName("Update User Password")
    void testUpdateUser() {
        User user = new User("testuser", "pass123");
        userRepository.save(user);

        user.setPassword("newpass");
        userRepository.save(user);

        User updated = userRepository.findById(user.getUid()).orElse(null);

        assertNotNull(updated, "Użytkownik powinien istnieć");
        assertEquals("newpass", updated.getPassword());
    }

    @Test
    @DisplayName("Delete User")
    void testDeleteUser() {
        User user = new User("todelete", "pass123");
        userRepository.save(user);

        int uid = user.getUid();

        userRepository.delete(user);

        assertTrue(
                userRepository.findById(uid).isEmpty(),
                "Użytkownik powinien zostać usunięty"
        );
    }

    @Test
    @DisplayName("Find All Users")
    void testFindAllUsers() {
        User user1 = new User("user1", "pass1");
        User user2 = new User("user2", "pass2");

        userRepository.save(user1);
        userRepository.save(user2);

        List<User> all = userRepository.findAll();

        assertEquals(2, all.size(), "Powinno być dokładnie 2 użytkowników");

        assertTrue(all.stream().anyMatch(u -> u.getLogin().equals("user1")));
        assertTrue(all.stream().anyMatch(u -> u.getLogin().equals("user2")));
    }

    @Test
    @DisplayName("Find Non-Existent User")
    void testFindNonExistentUser() {
        Optional<User> user = userRepository.findById(-1);

        assertTrue(
                user.isEmpty(),
                "Nieistniejący użytkownik powinien zwrócić Optional.empty()"
        );
    }

    @Test
    @DisplayName("Create User With Roles")
    void testCreateUserWithRoles() {
        User user = new User("testuser", "pass123");

        user.addRole("USER");
        user.addRole("ADMIN");

        userRepository.save(user);

        User found = userRepository.findById(user.getUid()).orElse(null);

        assertNotNull(found, "Użytkownik powinien istnieć");
        assertEquals(2, found.getRoles().size(), "Użytkownik powinien mieć 2 role");

        List<String> roles = found.getRoles()
                .stream()
                .map(UserRole::getRole)
                .toList();

        assertTrue(roles.contains("USER"));
        assertTrue(roles.contains("ADMIN"));
    }
}