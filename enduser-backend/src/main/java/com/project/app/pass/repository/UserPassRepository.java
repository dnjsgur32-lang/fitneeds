package com.project.app.pass.repository;

import com.project.app.pass.domain.PassStatus;
import com.project.app.pass.domain.UserPass;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserPassRepository extends JpaRepository<UserPass, Long> {
    
    List<UserPass> findByUserId(String userId);
    
    List<UserPass> findByUserIdAndStatus(String userId, PassStatus status);
    
    Optional<UserPass> findByUserPassIdAndUserId(Long userPassId, String userId);
}