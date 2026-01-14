package com.project.app.attendance.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.project.app.attendance.dto.AttendanceScheduleDto;
import com.project.app.attendance.dto.AttendanceUpdateRequest;
import com.project.app.attendance.dto.ScheduleDetailDto;
import com.project.app.attendance.service.AttendanceService;
import com.project.app.config.security.JwtTokenProvider;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/attendance")
@RequiredArgsConstructor
public class AttendanceController {

    private final AttendanceService attendanceService;
    private final JwtTokenProvider jwtTokenProvider;

    // 1️ 출석 관리 스케줄 목록
    @GetMapping
    public ResponseEntity<List<AttendanceScheduleDto>> getMySchedules(
            @RequestHeader(value = "Authorization", required = false) String authHeader
    ) {
        String loginUserId = extractUserIdFromToken(authHeader);
        return ResponseEntity.ok(
                attendanceService.getMySchedules(loginUserId)
        );
    }
    
 // 2️ 특정 스케줄 출석 상세 조회 - 해당 수업의 예약자 출결현황
    @GetMapping("/{schdId}")
    public ResponseEntity<ScheduleDetailDto> getScheduleDetail(
            @PathVariable("schdId") Long schdId,
            @RequestHeader(value = "Authorization", required = false) String authHeader
    ) {
        String loginUserId = extractUserIdFromToken(authHeader);
        return ResponseEntity.ok(
              attendanceService.getScheduleDetail(schdId, loginUserId)
        );
    }
    
  // 3 출석 상태 변경  
    @PatchMapping("/{schdId}/reservations/{reservationId}")
    public ResponseEntity<Void> updateAttendance(
            @PathVariable("schdId") Long schdId,
            @PathVariable("reservationId") Long reservationId,
            @RequestBody AttendanceUpdateRequest dto,
            @RequestHeader(value = "Authorization", required = false) String authHeader
    ) {
        String loginUserId = extractUserIdFromToken(authHeader);
        attendanceService.updateAttendanceStatus(
                schdId,
                reservationId,
                dto.getStatus(),
                loginUserId
        );
        return ResponseEntity.ok().build();
    }
    
    private String extractUserIdFromToken(String authHeader) {
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            String token = authHeader.substring(7);
            if (jwtTokenProvider.validateToken(token)) {
                return jwtTokenProvider.getUserPk(token);
            }
            throw new IllegalArgumentException("Token expired or invalid");
        }
        throw new IllegalArgumentException("Invalid or missing Authorization header");
    }

}