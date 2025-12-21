package com.project.app.pass.controller;

import com.project.app.pass.domain.PassLog;
import com.project.app.pass.domain.UserPass;
import com.project.app.pass.dto.request.UserPassCreateRequest;
import com.project.app.pass.service.UserPassService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/pass/passes")
@RequiredArgsConstructor
public class UserPassController {

    private final UserPassService userPassService;

    /**
     * 이용권 생성 (구매)
     *
     * 흐름:
     * 1. 클라이언트가 구매 요청
     * 2. DTO로 요청 데이터 수신
     * 3. Service에 그대로 전달
     */
    @PostMapping
    public ResponseEntity<UserPass> createUserPass(
            @RequestBody UserPassCreateRequest request
    ) {
        UserPass userPass = userPassService.createUserPass(
                request.getUserId(),
                request.getProductId(),
                request.getInitialCount()
        );

        return ResponseEntity.ok(userPass);
    }

    /**
     * 내 이용권 전체 조회
     */
    @GetMapping
    public ResponseEntity<List<UserPass>> getUserPasses(
            @RequestParam String userId
    ) {
        return ResponseEntity.ok(
                userPassService.getUserPasses(userId)
        );
    }

    /**
     * 활성 이용권 조회
     */
    @GetMapping("/active")
    public ResponseEntity<List<UserPass>> getActiveUserPasses(
            @RequestParam String userId
    ) {
        return ResponseEntity.ok(
                userPassService.getActiveUserPasses(userId)
        );
    }

    /**
     * 이용권 단건 조회
     */
    @GetMapping("/{userPassId}")
    public ResponseEntity<UserPass> getUserPass(
            @PathVariable Long userPassId,
            @RequestParam String userId
    ) {
        return userPassService.getUserPass(userPassId, userId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    /**
     * 이용권 사용 (1회 차감)
     */
    @PostMapping("/{userPassId}/use")
    public ResponseEntity<UserPass> useUserPass(
            @PathVariable Long userPassId,
            @RequestParam String userId
    ) {
        UserPass userPass = userPassService.useUserPass(userPassId, userId);
        return ResponseEntity.ok(userPass);
    }

    /**
     * 이용권 로그 조회 (이용권 기준)
     */
    @GetMapping("/{userPassId}/logs")
    public ResponseEntity<List<PassLog>> getPassLogs(
            @PathVariable Long userPassId
    ) {
        return ResponseEntity.ok(
                userPassService.getPassLogs(userPassId)
        );
    }
}
