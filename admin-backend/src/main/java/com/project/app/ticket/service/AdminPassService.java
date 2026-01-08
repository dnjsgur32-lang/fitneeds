package com.project.app.ticket.service;

import com.project.app.config.security.SecurityHelper;
import com.project.app.global.dto.BasePagingRequest;
import com.project.app.global.dto.PagedResponse;
import com.project.app.sportTypes.dto.SportSearchResponse;
import com.project.app.sportTypes.entity.SportType;
import com.project.app.sportTypes.repository.SportTypeRepository;
import com.project.app.ticket.dto.*;
import com.project.app.ticket.entity.PassLog;
import com.project.app.ticket.entity.UserPass;
import com.project.app.ticket.mapper.PassLogMapper;
import com.project.app.ticket.mapper.UserPassMapper;
import com.project.app.ticket.repository.PassLogRepository;
import com.project.app.ticket.repository.UserPassRepository;
import com.project.app.user.dto.UserSearchResponse;
import com.project.app.user.entity.User;
import com.project.app.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AdminPassService {

    private final UserPassMapper userPassMapper;
    private final UserPassRepository userPassRepository;
    private final UserRepository userRepository;
    private final SportTypeRepository sportTypeRepository;
    private final PassLogRepository passLogRepository;
    private final PassLogMapper passLogMapper;
    private final SecurityHelper securityHelper;

    public PagedResponse<UserPassResponse> getPassList(UserPassSearchRequest searchDto) {
        // 1. 전체 데이터 개수 조회 (페이징 계산용)
        int total = userPassMapper.countTicketList(searchDto);

        // 2. 현재 페이지 데이터 조회
        List<UserPassResponse> list = userPassMapper.selectTicketList(searchDto);

        // 3. 공통 래퍼에 담아 반환
        return PagedResponse.of(list, total, searchDto.paging());
    }

    /**
     * 특정 회원의 ACTIVE 상태 이용권 목록 조회
     *
     * @param userId 회원 ID
     * @return ACTIVE 상태의 이용권 목록
     */
    public List<UserPassResponse> getUserActivePasses(String userId) {
        // paging 파라미터에 충분히 큰 사이즈(예: 1000)를 명시적으로 전달합니다.
        BasePagingRequest allPasses = new BasePagingRequest(1, 1000, null, "DESC");
        UserPassSearchRequest searchDto = new UserPassSearchRequest(userId, null, null, "ACTIVE", allPasses);

        return userPassMapper.selectTicketList(searchDto);
    }

    public UserPassResponse getPassDetail(Long passId) {
        // 1. 엔티티 조회
        UserPass userPass = findPassById(passId);

        // 2. 이력 조회
        List<PassLogResponse> histories = passLogMapper.selectPassLogByPassId(passId);

        // 3. 팩토리 메서드로 깔끔하게 변환
        return UserPassResponse.of(userPass, histories);
    }

    @Transactional
    public void createPass(UserPassCreateRequest request) {
        // 1. 엔티티 조회 (검증)
        User user = userRepository.findById(request.userId())
                .orElseThrow(() -> new IllegalArgumentException("회원 정보를 찾을 수 없습니다."));

        SportType sportType = sportTypeRepository.findById(request.sportId())
                .orElseThrow(() -> new IllegalArgumentException("스포츠 종목 정보를 찾을 수 없습니다."));

        // 2. 기존 티켓 존재 여부 확인 (Entity 기반 메서드 사용)
        userPassRepository.findByUserAndSport(user, sportType)
                .ifPresentOrElse(
                        existingPass -> {
                            // Case A: 기존 티켓 존재 (Top-up)
                            existingPass.topUp(request.rmnCnt());
                            if (request.prodId() != null) existingPass.updateLastProduct(request.prodId());
                            saveHistory(existingPass, "MANUAL_ADD", request.rmnCnt(), "관리자 수동 추가");
                        },
                        () -> {
                            // Case B: 신규 생성
                            UserPass newPass = UserPass.builder()
                                    .user(user).sport(sportType)
                                    .passStatusCode(request.status() != null ? request.status() : "ACTIVE")
                                    .remainingCount(request.rmnCnt()).initCount(request.rmnCnt())
                                    .lastProdId(request.prodId()).build();
                            userPassRepository.save(newPass);
                            saveHistory(newPass, "MANUAL_REG", request.rmnCnt(), "관리자 수동 등록");
                        }
                );
    }

    @Transactional
    public void updatePass(Long passId, UserPassUpdateRequest request) {
        UserPass userPass = findPassById(passId);
        int chgCnt = userPass.updateRemainingCount(request.rmnCnt());

        if (chgCnt != 0) {
            saveHistory(userPass, "ADJUST", chgCnt, request.memo());
        }
    }

    @Transactional
    public void updatePassStatus(Long passId, String status) {
        UserPass userPass = findPassById(passId);
        String oldStatus = userPass.getPassStatusCode();

        // 오직 상태만 변경 (횟수 변경 로직 제외)
        userPass.updateStatus(status);

        // 로그 기록 (변동 수량은 0으로 기록)
        String memo = String.format("관리자에 의한 상태 변경: %s", status);
        saveHistory(userPass, "STATUS_CHG", 0, memo);

        log.info("이용권 상태 변경 완료: passId={}, {} -> {}", passId, oldStatus, status);
    }

    @Transactional
    public void deletePass(Long passId) {
        UserPass userPass = findPassById(passId);
        int remaining = userPass.getRemainingCount();

        userPass.updateInfo(0);
        userPass.updateStatus("DELETED");

        saveHistory(userPass, "MANUAL_DEL", -remaining, "관리자 삭제 처리(전액 회수)");
    }

    private UserPass findPassById(Long passId) {
        return userPassRepository.findById(passId)
                .orElseThrow(() -> new IllegalArgumentException("이용권 정보를 찾을 수 없습니다."));
    }

    /**
     * 사용자 검색 (이름 또는 ID로 검색)
     */
    public List<UserSearchResponse> searchUsers(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return List.of();
        }
        return userRepository.findByUserNameContainingOrUserIdContaining(keyword, keyword)
                .stream()
                .map(u -> new UserSearchResponse(u.getUserId(), u.getUserName()))
                .toList();
    }

    /**
     * 활성 스포츠 목록 조회
     */
    public List<SportSearchResponse> getActiveSports() {
        return sportTypeRepository.findByUseYnOrderBySportNm(true)
                .stream()
                .map(SportSearchResponse::from) // 훨씬 간결해진 참조 방식
                .toList();
    }

    private void saveHistory(UserPass userPass, String type, int chgCnt, String memo) {
        PassLog passLog = PassLog.builder()
                .userPass(userPass)
                .chgTypeCd(type)
                .chgCnt(chgCnt)
                .chgRsn(memo)
                .processedBy(securityHelper.getCurrentAdminOrNull())
                .build();

        passLogRepository.save(passLog);
    }
}
