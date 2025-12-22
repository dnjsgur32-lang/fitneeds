package com.project.app.pass.controller;

import com.project.app.pass.domain.PassLog;
import com.project.app.pass.service.PassLogService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

// 이용권 로그 조회 컨트롤러
// 이용권 증감 이력 조회 API 제공
// pass 도메인의 로그 조회 전용 진입점
@RestController
@RequestMapping("/api/pass/pass-logs")
@RequiredArgsConstructor
public class PassLogController {

    private final PassLogService passLogService;

    // 사용자 기준 이용권 로그 전체 조회
    @GetMapping
    public ResponseEntity<List<PassLog>> getPassLogsByUser(
            @RequestParam String userId
    ) {
        return ResponseEntity.ok(
                passLogService.getPassLogsByUserId(userId)
        );
    }

    // 특정 이용권 로그 조회
    @GetMapping("/{userPassId}")
    public ResponseEntity<List<PassLog>> getPassLogsByUserPass(
            @PathVariable Long userPassId
    ) {
        return ResponseEntity.ok(
                passLogService.getPassLogsByUserPassId(userPassId)
        );
    }
}