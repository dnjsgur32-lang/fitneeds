package com.project.app.pass.service;

import com.project.app.pass.domain.PassActionType;
import com.project.app.pass.domain.PassLog;
import com.project.app.pass.domain.PassStatus;
import com.project.app.pass.domain.UserPass;
import com.project.app.pass.exception.UserPassInsufficientCountException;
import com.project.app.pass.exception.UserPassInvalidStateException;
import com.project.app.pass.exception.UserPassNotFoundException;
import com.project.app.pass.repository.PassLogRepository;
import com.project.app.pass.repository.UserPassRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class UserPassService {
    
    private final UserPassRepository userPassRepository;
    private final PassLogRepository passLogRepository;
    
    @Transactional
    public UserPass createUserPass(String userId, String passName, String passType, Integer totalCount, LocalDateTime startDate, LocalDateTime endDate) {
        UserPass userPass = new UserPass();
        userPass.setUserId(userId);
        userPass.setPassName(passName);
        userPass.setPassType(passType);
        userPass.setTotalCount(totalCount);
        userPass.setRemainingCount(totalCount);
        userPass.setStatus(PassStatus.ACTIVE);
        userPass.setStartDate(startDate);
        userPass.setEndDate(endDate);

        
        UserPass savedUserPass = userPassRepository.save(userPass);
        
        createPassLog(savedUserPass.getUserPassId(), userId, PassActionType.CREATE, 0, totalCount, "이용권 생성");
        
        return savedUserPass;
    }
    
    @Transactional
    public UserPass useUserPass(Long userPassId, String userId) {
        UserPass userPass = userPassRepository.findByUserPassIdAndUserId(userPassId, userId)
                .orElseThrow(UserPassNotFoundException::new);
        
        if (userPass.getStatus() != PassStatus.ACTIVE) {
            throw new UserPassInvalidStateException("사용할 수 없는 이용권입니다.");
        }
        
        if (userPass.getRemainingCount() <= 0) {
            throw new UserPassInsufficientCountException();
        }
        
        userPass.setRemainingCount(userPass.getRemainingCount() - 1);

        
        if (userPass.getRemainingCount() == 0) {
            userPass.setStatus(PassStatus.USED_UP);
        }
        
        UserPass savedUserPass = userPassRepository.save(userPass);
        
        createPassLog(userPassId, userId, PassActionType.USE, -1, userPass.getRemainingCount(), "이용권 사용");
        
        return savedUserPass;
    }
    
    @Transactional(readOnly = true)
    public List<UserPass> getUserPasses(String userId) {
        return userPassRepository.findByUserId(userId);
    }
    
    @Transactional(readOnly = true)
    public List<UserPass> getActiveUserPasses(String userId) {
        return userPassRepository.findByUserIdAndStatus(userId, PassStatus.ACTIVE);
    }
    
    @Transactional(readOnly = true)
    public Optional<UserPass> getUserPass(Long userPassId, String userId) {
        return userPassRepository.findByUserPassIdAndUserId(userPassId, userId);
    }
    
    @Transactional
    public void createPassLog(Long userPassId, String userId, PassActionType actionType, Integer countChange, Integer remainingCountAfter, String description) {
        PassLog passLog = new PassLog();
        passLog.setUserPassId(userPassId);
        passLog.setUserId(userId);
        passLog.setActionType(actionType);
        passLog.setCountChange(countChange);
        passLog.setRemainingCountAfter(remainingCountAfter);
        passLog.setDescription(description);

        
        passLogRepository.save(passLog);
    }
    
    @Transactional(readOnly = true)
    public List<PassLog> getUserPassLogs(String userId) {
        return passLogRepository.findByUserIdOrderByRegDtDesc(userId);
    }
    
    @Transactional(readOnly = true)
    public List<PassLog> getPassLogs(Long userPassId) {
        return passLogRepository.findByUserPassId(userPassId);
    }
}