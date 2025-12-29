package com.project.app.user.repository;

import com.project.app.user.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, String> {
    boolean existsByUserId(String userId);

    boolean existsByEmail(String email);

    Optional<User> findByUserId(String userId);

    Optional<User> getUserByEmailAndRole(String email, String role);

    Optional<User> getUserByEmail(String email);

    // 사용자 검색용 (이름 또는 ID로 검색)
    List<User> findByUserNameContainingOrUserIdContaining(String userName, String userId);
}