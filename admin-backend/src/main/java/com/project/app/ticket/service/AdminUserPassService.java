package com.project.app.ticket.service;

import com.project.app.config.security.SecurityHelper;
import com.project.app.product.entity.SportType;
import com.project.app.product.repository.SportTypeRepository;
import com.project.app.ticket.dto.*;
import com.project.app.ticket.entity.UserPass;
import com.project.app.ticket.entity.PassLog;
import com.project.app.ticket.mapper.UserPassMapper;
import com.project.app.ticket.repository.UserPassRepository;
import com.project.app.ticket.repository.PassLogRepository;
import com.project.app.user.entity.User;
import com.project.app.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AdminUserPassService {

    private final UserPassMapper userPassMapper;
    private final UserPassRepository ticketRepository;
    private final UserRepository userRepository;
    private final SportTypeRepository sportTypeRepository;
    private final PassLogRepository passLogRepository;
    private final SecurityHelper securityHelper;

    public List<UserPassResponse> getTicketList(UserPassSearchDto searchDto) {
        return userPassMapper.selectTicketList(searchDto);
    }

    public UserPassResponse getTicketDetail(Long ticketId) {
        UserPass userPass = findTicketById(ticketId);
        return new UserPassResponse(
                userPass.getPassId(),
                userPass.getUser().getUserName(),
                userPass.getSport().getSportNm(),
                userPass.getPassStatusCode(),
                userPass.getRemainingCount(),
                userPass.getRegDt()
        );
    }

    @Transactional
    public void createTicket(UserPassCreateRequest request) {
        User user = userRepository.findById(request.userId())
                .orElseThrow(() -> new IllegalArgumentException("회원 정보를 찾을 수 없습니다."));
        SportType sportType = sportTypeRepository.findById(request.sportId())
                .orElseThrow(() -> new IllegalArgumentException("스포츠 종목 정보를 찾을 수 없습니다."));

        UserPass userPass = ticketRepository.findByUserAndSportType(user, sportType)
                .orElse(null);

        if (userPass != null) {
            int oldCnt = userPass.getRemainingCount();
            int newCnt = oldCnt + request.rmnCnt();
            userPass.updateInfo(newCnt);
            saveHistory(userPass, "MANUAL_ADD", request.rmnCnt(), "관리자 수동 추가");
        } else {
            userPass = UserPass.builder()
                    .user(user)
                    .sport(sportType)
                    .RemainingCount(request.rmnCnt())
                    .passStatusCode(request.status() != null ? request.status() : "ACTIVE")
                    .initCount(request.rmnCnt())
                    .build();
            ticketRepository.save(userPass);
            saveHistory(userPass, "MANUAL_REG", request.rmnCnt(), "관리자 수동 등록");
        }
    }

    @Transactional
    public void updateTicket(Long ticketId, UserPassUpdateRequest request) {
        UserPass userPass = findTicketById(ticketId);
        int oldCnt = userPass.getRemainingCount();
        int newCnt = request.rmnCnt();

        userPass.updateInfo(newCnt);

        int chgCnt = newCnt - oldCnt;
        if (chgCnt != 0) {
            saveHistory(userPass, "ADJUST", chgCnt, request.memo());
        }
    }

    @Transactional
    public void updateTicketStatus(Long ticketId, String status) {
        UserPass userPass = findTicketById(ticketId);
        String oldStatus = userPass.getPassStatusCode();

        userPass.updateStatus(status);

        String memo = String.format("상태 변경 (%s -> %s)", oldStatus, status);
        saveHistory(userPass, "STATUS_CHG", 0, memo);
    }

    @Transactional
    public void deleteTicket(Long ticketId) {
        UserPass userPass = findTicketById(ticketId);
        int remaining = userPass.getRemainingCount();

        userPass.updateInfo(0);
        userPass.updateStatus("DELETED");

        saveHistory(userPass, "MANUAL_DEL", -remaining, "관리자 삭제 처리(전액 회수)");
    }

    private UserPass findTicketById(Long ticketId) {
        return ticketRepository.findById(ticketId)
                .orElseThrow(() -> new IllegalArgumentException("이용권 정보를 찾을 수 없습니다."));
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

