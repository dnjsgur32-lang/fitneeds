package com.project.app.pass.service;

import com.project.app.pass.domain.PassLog;
import com.project.app.pass.repository.PassLogRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * [PASS - 조회 전용 서비스]
 *
 * ✔ 로그 조회만 담당
 * ❌ 로그 생성/변경 절대 없음
 * ❌ 비즈니스 로직 없음
 */
@Service
@RequiredArgsConstructor
public class PassLogService {

    private final PassLogRepository passLogRepository;

    @Transactional(readOnly = true)
    public List<PassLog> getPassLogsByUserId(String userId) {
        return passLogRepository.findByUserIdOrderByRegDtDesc(userId);
    }

    @Transactional(readOnly = true)
    public List<PassLog> getPassLogsByUserPassId(Long userPassId) {
        return passLogRepository.findByUserPassId(userPassId);
    }
}
