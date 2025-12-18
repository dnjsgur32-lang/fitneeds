package com.project.app.pass.repository;

import com.project.app.pass.domain.PassLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PassLogRepository extends JpaRepository<PassLog, Long> {
    
    List<PassLog> findByUserPassId(Long userPassId);
    
    List<PassLog> findByUserId(String userId);
    
    List<PassLog> findByUserIdOrderByRegDtDesc(String userId);
}