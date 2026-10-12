package com.pdk.data.user;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Integer> {
    // tutaj możesz dodawać metody typu findByLogin, findByPassword itp.
    Optional<User> findByLogin(String login);
}