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

import java.util.List;
import java.util.Optional;

// 이용권 핵심 비즈니스 로직 서비스
// 이용권 생성/사용/조회 및 로그 기록 담당
// pass_trade에서 거래 시 이용권 조작을 위해 호출됨
@Service
@RequiredArgsConstructor
public class UserPassService {

    private final UserPassRepository userPassRepository;
    private final PassLogRepository passLogRepository;

    // 이용권 생성 (구매)
    // 상품 기반 이용권 생성 및 구매 로그 기록
    @Transactional
    public UserPass createUserPass(String userId, Long productId, Integer initialCount) {

        UserPass userPass = new UserPass();
        userPass.setUserId(userId);
        userPass.setProductId(productId);
        userPass.setInitialCount(initialCount);
        userPass.setRemainingCount(initialCount);
        userPass.setStatus(PassStatus.ACTIVE);

        UserPass savedUserPass = userPassRepository.save(userPass);

        // 로그 기록 (구매)
        createPassLog(
                savedUserPass.getUserPassId(),
                userId,
                PassActionType.BUY,
                initialCount,
                "이용권 구매"
        );

        return savedUserPass;
    }

    // 이용권 1회 사용
    // 잔여 수량 차감 및 사용 로그 기록
    @Transactional
    public UserPass useUserPass(Long userPassId, String userId) {

        UserPass userPass = userPassRepository
                .findByUserPassIdAndUserId(userPassId, userId)
                .orElseThrow(UserPassNotFoundException::new);

        if (userPass.getStatus() != PassStatus.ACTIVE) {
            throw new UserPassInvalidStateException("사용할 수 없는 이용권입니다.");
        }

        if (userPass.getRemainingCount() <= 0) {
            throw new UserPassInsufficientCountException();
        }

        // 차감
        userPass.setRemainingCount(userPass.getRemainingCount() - 1);

        if (userPass.getRemainingCount() == 0) {
            userPass.setStatus(PassStatus.USED_UP);
        }

        UserPass savedUserPass = userPassRepository.save(userPass);

        // 로그 기록 (사용)
        createPassLog(
                userPassId,
                userId,
                PassActionType.USE,
                -1,
                "이용권 사용"
        );

        return savedUserPass;
    }

    // 사용자 보유 이용권 전체 조회
    @Transactional(readOnly = true)
    public List<UserPass> getUserPasses(String userId) {
        return userPassRepository.findByUserId(userId);
    }

    // 사용자 활성 이용권 조회
    @Transactional(readOnly = true)
    public List<UserPass> getActiveUserPasses(String userId) {
        return userPassRepository.findByUserIdAndStatus(userId, PassStatus.ACTIVE);
    }

    // 이용권 단건 조회
    @Transactional(readOnly = true)
    public Optional<UserPass> getUserPass(Long userPassId, String userId) {
        return userPassRepository.findByUserPassIdAndUserId(userPassId, userId);
    }

    // PASS_LOG 생성
    // 이용권 증감 이력 기록용 (구매/사용/판매 등)
    @Transactional
    public void createPassLog(
            Long userPassId,
            String userId,
            PassActionType actionType,
            Integer countChange,
            String description
    ) {
        PassLog passLog = new PassLog();
        passLog.setUserPassId(userPassId);
        passLog.setUserId(userId);
        passLog.setActionType(actionType);
        passLog.setCountChange(countChange);
        passLog.setDescription(description);

        passLogRepository.save(passLog);
    }

    // 사용자 기준 로그 조회
    @Transactional(readOnly = true)
    public List<PassLog> getUserPassLogs(String userId) {
        return passLogRepository.findByUserIdOrderByRegDtDesc(userId);
    }

    // 이용권 기준 로그 조회
    @Transactional(readOnly = true)
    public List<PassLog> getPassLogs(Long userPassId) {
        return passLogRepository.findByUserPassId(userPassId);
    }
}