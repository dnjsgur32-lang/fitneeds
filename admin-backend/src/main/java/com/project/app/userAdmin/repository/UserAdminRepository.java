package com.project.app.userAdmin.repository;

import com.project.app.userAdmin.entity.UserAdmin;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserAdminRepository extends JpaRepository<UserAdmin, String> {
    boolean existsByUserId(String userId);

    boolean existsByEmail(String email);

    Optional<UserAdmin> findByUserId(String userId);

    Optional<UserAdmin> getUserByEmailAndRole(String email, String role);

    Optional<UserAdmin> getUserByEmail(String email);
}