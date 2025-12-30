package com.project.app.pass.controller;

import com.project.app.pass.domain.PassLog;
import com.project.app.pass.domain.UserPass;
import com.project.app.pass.dto.request.UserPassCreateRequest;
import com.project.app.pass.service.UserPassService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

// 이용권 기본 기능 컨트롤러
// 이용권 생성/사용/조회 API 제공
// pass 도메인의 핵심 진입점
@Tag(name = "이용권 API", description = "이용권 생성/사용/조회")
@RestController
@RequestMapping("/api/pass/passes")
@RequiredArgsConstructor
public class UserPassController {

    private final UserPassService userPassService;

    // 이용권 생성 (구매)
    // 클라이언트가 구매 요청 시 호출
    @Operation(summary = "이용권 구매", description = "새로운 이용권을 구매하여 생성합니다.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "이용권 구매 성공"),
            @ApiResponse(responseCode = "400", description = "잘못된 요청"),
            @ApiResponse(responseCode = "500", description = "서버 오류")
        })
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

    // 내 이용권 전체 조회
    @Operation(summary = "이용권 목록 조회", description = "사용자가 보유한 모든 이용권을 조회합니다.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "이용권 목록 조회 성공"),
            @ApiResponse(responseCode = "500", description = "서버 오류")
        })
    @GetMapping
    public ResponseEntity<List<UserPass>> getUserPasses(
            @RequestParam String userId
    ) {
        return ResponseEntity.ok(
                userPassService.getUserPasses(userId)
        );
    }

    // 활성 이용권 조회
    @Operation(summary = "활성 이용권 조회", description = "사용자가 보유한 활성 상태의 이용권만 조회합니다.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "활성 이용권 조회 성공"),
            @ApiResponse(responseCode = "500", description = "서버 오류")
        })
    @GetMapping("/active")
    public ResponseEntity<List<UserPass>> getActiveUserPasses(
            @RequestParam String userId
    ) {
        return ResponseEntity.ok(
                userPassService.getActiveUserPasses(userId)
        );
    }

    // 이용권 단건 조회
    @Operation(summary = "이용권 상세 조회", description = "특정 이용권의 상세 정보를 조회합니다.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "이용권 상세 조회 성공"),
            @ApiResponse(responseCode = "404", description = "이용권 조회 실패"),
            @ApiResponse(responseCode = "500", description = "서버 오류")
        })
    @GetMapping("/{userPassId}")
    public ResponseEntity<UserPass> getUserPass(
            @PathVariable Long userPassId,
            @RequestParam String userId
    ) {
        return userPassService.getUserPass(userPassId, userId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // 이용권 사용 (1회 차감)
    @Operation(summary = "이용권 사용", description = "이용권을 1회 사용하여 잔여 횟수를 차감합니다.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "이용권 사용 성공"),
            @ApiResponse(responseCode = "400", description = "잘못된 요청"),
            @ApiResponse(responseCode = "500", description = "서버 오류")
        })
    @PostMapping("/{userPassId}/use")
    public ResponseEntity<UserPass> useUserPass(
            @PathVariable Long userPassId,
            @RequestParam String userId
    ) {
        UserPass userPass = userPassService.useUserPass(userPassId, userId);
        return ResponseEntity.ok(userPass);
    }

    // 이용권 로그 조회 (이용권 기준)
    @Operation(summary = "이용권 로그 조회", description = "특정 이용권의 사용 이력을 조회합니다.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "이용권 로그 조회 성공"),
            @ApiResponse(responseCode = "500", description = "서버 오류")
        })
    @GetMapping("/{userPassId}/logs")
    public ResponseEntity<List<PassLog>> getPassLogs(
            @PathVariable Long userPassId
    ) {
        return ResponseEntity.ok(
                userPassService.getPassLogs(userPassId)
        );
    }
}