package com.pdk.data.user;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface UserRoleRepository extends JpaRepository<UserRole, Integer> {
    
    @Query("SELECT ur FROM UserRole ur WHERE ur.user.uid = :userId")
    List<UserRole> findByUserId(@Param("userId") int userId);

    List<UserRole> findByRole(String role);
}
