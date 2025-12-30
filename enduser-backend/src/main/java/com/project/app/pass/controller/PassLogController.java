package com.project.app.pass.controller;

import com.project.app.pass.domain.PassLog;
import com.project.app.pass.service.PassLogService;
import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;


// 이용권 로그 조회 컨트롤러
// 이용권 증감 이력 조회 API 제공
// pass 도메인의 로그 조회 전용 진입점

@Tag(name = "이용권 로그 조회 API", description = "이용권 사용 및 증감 이력조회")
@RestController
@RequestMapping("/api/pass/pass-logs")
@RequiredArgsConstructor
public class PassLogController {

    private final PassLogService passLogService;

    // 사용자 기준 이용권 로그 전체 조회
    @Operation(summary = "사용자 이용권 로그 조회", description = "사용자의 모든 이용권 사용 이력을 조회합니다.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "사용자 이용권 로그 조회 성공"),
            @ApiResponse(responseCode = "400", description = "잘못된 사용자id"),
            @ApiResponse(responseCode = "500", description = "서버 오류")
        })
    @GetMapping
    public ResponseEntity<List<PassLog>> getPassLogsByUser(
            @RequestParam String userId
    ) {
        return ResponseEntity.ok(
                passLogService.getPassLogsByUserId(userId)
        );
    }

    // 특정 이용권 로그 조회
    @Operation(summary = "이용권별 로그 조회", description = "특정 이용권의 사용 이력을 조회합니다.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "이용권 로그 조회 성공"),
            @ApiResponse(responseCode = "404", description = "이용권 로그 조회 실패"),
            @ApiResponse(responseCode = "500", description = "서버 오류")
        })
    @GetMapping("/{userPassId}")
    public ResponseEntity<List<PassLog>> getPassLogsByUserPass(
            @PathVariable Long userPassId
    ) {
        return ResponseEntity.ok(
                passLogService.getPassLogsByUserPassId(userPassId)
        );
    }
}