package com.project.app.pass.repository;

import com.project.app.pass.domain.PassLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

// 이용권 로그 데이터 접근 계층
// PASS_LOG 테이블 조회 담당
// 이용권 증감 이력 추적을 위한 Repository
@Repository
public interface PassLogRepository extends JpaRepository<PassLog, Long> {
    
    // 특정 이용권의 로그 조회
    List<PassLog> findByUserPassId(Long userPassId);
    
    // 사용자별 로그 조회
    List<PassLog> findByUserId(String userId);
    
    // 사용자별 로그 조회 (최신순)
    List<PassLog> findByUserIdOrderByRegDtDesc(String userId);
}