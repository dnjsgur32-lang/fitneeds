package com.project.app.pass.repository;

import com.project.app.pass.domain.PassStatus;
import com.project.app.pass.domain.UserPass;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

// 이용권 데이터 접근 계층
// USER_PASS 테이블 CRUD 담당
// pass_trade에서 거래 시 이용권 조회/수정을 위해 호출됨
@Repository
public interface UserPassRepository extends JpaRepository<UserPass, Long> {
    
    // 사용자별 이용권 목록 조회
    List<UserPass> findByUserId(String userId);
    
    // 사용자별 특정 상태 이용권 조회
    List<UserPass> findByUserIdAndStatus(String userId, PassStatus status);
    
    // 이용권 ID와 사용자 ID로 단건 조회
    Optional<UserPass> findByUserPassIdAndUserId(Long userPassId, String userId);
}