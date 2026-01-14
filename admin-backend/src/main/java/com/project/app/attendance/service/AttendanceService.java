package com.project.app.attendance.service;

import java.util.List;

import java.util.Map;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.project.app.attendance.dto.AttendanceScheduleDto;
import com.project.app.attendance.dto.ReservationDto;
import com.project.app.attendance.dto.ScheduleDetailDto;
import com.project.app.attendance.dto.SummaryDto;
import com.project.app.attendance.entity.AttendanceStatus;
import com.project.app.attendance.repository.AttendanceScheduleRepositoryImpl;
import com.project.app.attendance.repository.AttendanceReservationRepository;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AttendanceService {

    private final AttendanceScheduleRepositoryImpl scheduleRepository;
    private final AttendanceReservationRepository reservationRepository;

    public List<AttendanceScheduleDto> getMySchedules(String loginUserId) {
        List<Map<String, Object>> schedules = scheduleRepository.findByUserId(loginUserId);

        return schedules.stream()
                .map(s -> {
                    Number currentCountNum = (Number) s.get("currentCount");
                    Number maxCountNum = (Number) s.get("maxCount");

                    return AttendanceScheduleDto.of(
                        ((Number) s.get("schdId")).longValue(),
                        (String) s.get("user_id"), // 수정
                        String.valueOf(s.get("strtDt")),
                        String.valueOf(s.get("strtTm")),
                        String.valueOf(s.get("endTm")),
                        (String) s.get("branchName"),
                        (String) s.get("programName"),
                        currentCountNum != null ? currentCountNum.intValue() : 0,
                        maxCountNum != null ? maxCountNum.intValue() : 0,
                        (String) s.get("sttsCd")
                    );
                })
                .toList();
    }

    public ScheduleDetailDto getScheduleDetail(Long schdId, String loginUserId) {

        Map<String, Object> schedule = scheduleRepository.findBySchdId(schdId);
        if (schedule == null) {
            throw new IllegalArgumentException("출석 스케줄이 없습니다.");
        }

        if (!schedule.get("user_id").equals(loginUserId)) { // 수정
            throw new AccessDeniedException("접근 권한 없음");
        }

        List<Map<String, Object>> reservations = reservationRepository.findReservationsBySchdId(schdId);

        List<ReservationDto> reservationDtos = reservations.stream()
            .map(r -> ReservationDto.of(
                ((Number) r.get("rsv_id")).longValue(),
                (String) r.get("user_id"),
                (String) r.get("user_name"),
                (String) r.get("phone_number"),
                (String) r.get("stts_cd"),
                String.valueOf(r.get("rsv_dt")),
                String.valueOf(r.get("rsv_time"))
            ))
            .toList();

        int total = reservationDtos.size();
        int attended = (int) reservationDtos.stream()
                .filter(r -> "ATTENDED".equals(r.getSttsCd()))
                .count();
        int absent = (int) reservationDtos.stream()
                .filter(r -> "ABSENT".equals(r.getSttsCd()))
                .count();

        // SummaryDto 순서: reserved(total), canceled(absent), attended
        return ScheduleDetailDto.of(
                SummaryDto.of(total, absent, attended),
                reservationDtos
        );
    }

    @Transactional
    public void updateAttendanceStatus(
            Long schdId,
            Long reservationId,
            AttendanceStatus status,
            String loginUserId
    ) {
        Map<String, Object> schedule = scheduleRepository.findBySchdId(schdId);
        if (schedule == null) {
            throw new IllegalArgumentException("출석 스케줄이 없습니다.");
        }

        if (!schedule.get("user_id").equals(loginUserId)) { // 수정
            throw new AccessDeniedException("접근 권한 없음");
        }

        String sttsCd = switch (status) {
            case ATTENDED -> "ATTENDED";
            case ABSENT -> "ABSENT";
            case UNCHECKED -> "UNCHECKED";
        };

        reservationRepository.updateStatus(reservationId, sttsCd);
    }
}
