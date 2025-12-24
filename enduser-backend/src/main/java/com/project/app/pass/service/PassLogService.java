package com.project.app.pass.service;

import com.project.app.pass.domain.PassLog;
import com.project.app.pass.repository.PassLogRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

// 이용권 로그 조회 서비스
// 이용권 증감 이력 조회 담당
// pass 도메인의 로그 조회 전용 서비스
@Service
@RequiredArgsConstructor
public class PassLogService {
    
    private final PassLogRepository passLogRepository;
    
    // 사용자별 이용권 로그 조회
    @Transactional(readOnly = true)
    public List<PassLog> getPassLogsByUserId(String userId) {
        return passLogRepository.findByUserIdOrderByRegDtDesc(userId);
    }
    
    // 특정 이용권의 로그 조회
    @Transactional(readOnly = true)
    public List<PassLog> getPassLogsByUserPassId(Long userPassId) {
        return passLogRepository.findByUserPassId(userPassId);
    }
}