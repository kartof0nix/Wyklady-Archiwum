package com.pdk.data.user;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.transaction.annotation.Transactional;

import com.pdk.data.CZ.CzRouteRepository;
import com.pdk.data.PKP.PkpRouteRepository;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
public class UserRoleRepositoryTest {

    @MockitoBean
    private PkpRouteRepository pkpRouteRepository;

    @MockitoBean
    private CzRouteRepository czRouteRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private UserRoleRepository userRoleRepository;

    @Test
    @DisplayName("Add role to user")
    void testAddRoleToUser() {
        User user = new User("testuser", "pass123");
        user.addRole("USER");
        userRepository.save(user);

        User found = userRepository.findById(user.getUid()).orElse(null);
        assertNotNull(found, "User should exist");
        assertEquals(1, found.getRoles().size(), "User should have 1 role");
        assertEquals("USER", found.getRoles().get(0).getRole());
    }

    @Test
    @DisplayName("Add multiple roles to user")
    void testAddMultipleRolesToUser() {
        User user = new User("testuser", "pass123");
        user.addRole("USER");
        user.addRole("MODERATOR");
        user.addRole("ADMIN");
        userRepository.save(user);

        User found = userRepository.findById(user.getUid()).orElse(null);
        assertNotNull(found, "User should exist");
        assertEquals(3, found.getRoles().size(), "User should have 3 roles");

        List<String> roleStrings = found.getRoles().stream()
            .map(UserRole::getRole)
            .toList();
        assertTrue(roleStrings.contains("USER"));
        assertTrue(roleStrings.contains("MODERATOR"));
        assertTrue(roleStrings.contains("ADMIN"));
    }

    @Test
    @DisplayName("Remove role from user")
    void testRemoveRoleFromUser() {
        User user = new User("testuser", "pass123");
        user.addRole("USER");
        user.addRole("MODERATOR");
        userRepository.save(user);

        User found = userRepository.findById(user.getUid()).orElse(null);
        assertNotNull(found, "User should exist");
        assertEquals(2, found.getRoles().size(), "User should have 2 roles");

        found.removeRole("MODERATOR");
        userRepository.save(found);

        User updated = userRepository.findById(user.getUid()).orElse(null);
        assertNotNull(updated, "User should exist");
        assertEquals(1, updated.getRoles().size(), "User should have 1 role after removal");
        assertEquals("USER", updated.getRoles().get(0).getRole());
    }

    @Test
    @DisplayName("Find roles by user id")
    void testFindRolesByUserId() {
        User user = new User("testuser", "pass123");
        user.addRole("USER");
        user.addRole("MODERATOR");
        userRepository.save(user);

        List<UserRole> roles = userRoleRepository.findByUserId(user.getUid());
        assertEquals(2, roles.size(), "Should find 2 roles for user");
        assertTrue(roles.stream().map(UserRole::getRole).toList().contains("USER"));
        assertTrue(roles.stream().map(UserRole::getRole).toList().contains("MODERATOR"));
    }

    @Test
    @DisplayName("Find users by role")
    void testFindUsersByRole() {
        User user1 = new User("user1", "pass1");
        user1.addRole("USER");
        user1.addRole("ADMIN");
        userRepository.save(user1);

        User user2 = new User("user2", "pass2");
        user2.addRole("USER");
        userRepository.save(user2);

        User user3 = new User("user3", "pass3");
        user3.addRole("MODERATOR");
        userRepository.save(user3);

        List<UserRole> admins = userRoleRepository.findByRole("ADMIN");
        assertEquals(1, admins.size(), "Should find 1 admin");
        assertEquals(user1.getUid(), admins.get(0).getUser().getUid());

        List<UserRole> users = userRoleRepository.findByRole("USER");
        assertEquals(2, users.size(), "Should find 2 users with USER role");
    }

    @Test
    @DisplayName("User with no roles")
    void testUserWithNoRoles() {
        User user = new User("norolesuser", "pass123");
        userRepository.save(user);

        User found = userRepository.findById(user.getUid()).orElse(null);
        assertNotNull(found, "User should exist");
        assertNotNull(found.getRoles(), "Roles list should not be null");
        assertTrue(found.getRoles().isEmpty(), "User should have no roles");
    }

    @Test
    @DisplayName("Delete user cascades to delete roles")
    void testDeleteUserDeletesRoles() {
        User user = new User("todelete", "pass123");
        user.addRole("USER");
        user.addRole("ADMIN");
        userRepository.save(user);

        int uid = user.getUid();
        List<UserRole> rolesBefore = userRoleRepository.findByUserId(uid);
        assertEquals(2, rolesBefore.size(), "User should have 2 roles");

        userRepository.delete(user);

        List<UserRole> rolesAfter = userRoleRepository.findByUserId(uid);
        assertTrue(rolesAfter.isEmpty(), "All roles should be deleted when user is deleted");
    }

    @Test
    @DisplayName("Duplicate roles are prevented by unique constraint")
    void testDuplicateRolesNotAdded() {
        User user = new User("testuser", "pass123");
        user.addRole("USER");
        userRepository.save(user);

        // Try to add the same role again - in-memory it will work
        user.addRole("USER");

        // But when we try to save, the database unique constraint should prevent it
        assertThrows(org.springframework.dao.DataIntegrityViolationException.class,
            () -> userRepository.save(user),
            "Saving duplicate roles should raise DataIntegrityViolationException");
    }

    @Test
    @DisplayName("Role names are case-sensitive")
    void testRoleNamesCaseSensitive() {
        User user = new User("testuser", "pass123");
        user.addRole("USER");
        user.addRole("user");
        userRepository.save(user);

        User found = userRepository.findById(user.getUid()).orElse(null);
        assertNotNull(found, "User should exist");
        assertEquals(2, found.getRoles().size(), "USER and user are different roles");

        List<String> roles = found.getRoles().stream()
            .map(UserRole::getRole)
            .toList();
        assertTrue(roles.contains("USER"));
        assertTrue(roles.contains("user"));
    }

    @Test
    @DisplayName("Update user and maintain roles")
    void testUpdateUserMaintainsRoles() {
        User user = new User("testuser", "oldpass");
        user.addRole("USER");
        user.addRole("MODERATOR");
        userRepository.save(user);

        User found = userRepository.findById(user.getUid()).orElse(null);
        assertNotNull(found, "User should exist");
        found.setPassword("newpass");
        userRepository.save(found);

        User updated = userRepository.findById(user.getUid()).orElse(null);
        assertNotNull(updated, "User should exist");
        assertEquals("newpass", updated.getPassword());
        assertEquals(2, updated.getRoles().size(), "Roles should be maintained");
        assertTrue(updated.getRoles().stream()
            .map(UserRole::getRole)
            .toList()
            .contains("USER"));
    }
}
