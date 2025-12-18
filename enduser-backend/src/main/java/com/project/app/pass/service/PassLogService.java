package com.project.app.pass.service;

import com.project.app.pass.domain.PassLog;
import com.project.app.pass.repository.PassLogRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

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