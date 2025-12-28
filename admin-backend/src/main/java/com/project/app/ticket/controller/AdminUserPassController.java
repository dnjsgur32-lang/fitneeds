package com.project.app.ticket.controller;

import com.project.app.ticket.dto.*;
import com.project.app.ticket.service.AdminUserPassService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = "[관리자] 회원이용권 관리", description = "회원 이용권 조회, 수동 등록, 수정, 삭제 API")
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/member-tickets")
public class AdminUserPassController {

    private final AdminUserPassService userPassService;

    @Operation(summary = "이용권 목록 조회", description = "검색 조건(회원명, 스포츠명, 상태)에 따라 전체 목록을 반환합니다. (페이지네이션 프론트 처리)")
    @GetMapping
    public ResponseEntity<List<UserPassResponse>> getTickets(
            @Parameter(hidden = true) @RequestHeader("Authorization") String authorization,
            @RequestParam(required = false) String username,
            @RequestParam(required = false) String sportName,
            @RequestParam(required = false) String status
    ) {
        UserPassSearchDto searchDto = new UserPassSearchDto(username, sportName, status);
        List<UserPassResponse> list = userPassService.getTicketList(searchDto);
        return ResponseEntity.ok(list);
    }

    @Operation(summary = "이용권 상세 조회", description = "관리자가 특정 회원의 이용권을 상세 조회합니다.")
    @GetMapping("/{id}")
    public ResponseEntity<UserPassResponse> getTicket(
            @Parameter(hidden = true) @RequestHeader("Authorization") String authorization,
            @PathVariable Long id
    ) {
        UserPassResponse response = userPassService.getTicketDetail(id);
        return ResponseEntity.ok(response);
    }

    @Operation(summary = "이용권 수동 등록", description = "관리자가 특정 회원에게 이용권을 직접 부여합니다. (초기 이력 생성됨)")
    @PostMapping
    public ResponseEntity<String> createTicket(
            @Parameter(hidden = true) @RequestHeader("Authorization") String authorization,
            @Valid @RequestBody UserPassCreateRequest request
    ) {
        userPassService.createTicket(request);
        return ResponseEntity.ok("이용권이 등록되었습니다.");
    }

    @Operation(summary = "이용권 정보 수정", description = "횟수 오류 수정 등을 수행합니다. 변경 시 이력(History)이 남습니다.")
    @PutMapping("/{id}")
    public ResponseEntity<String> updateTicket(
            @Parameter(hidden = true) @RequestHeader("Authorization") String authorization,
            @PathVariable Long id,
            @Valid @RequestBody UserPassUpdateRequest request
    ) {
        userPassService.updateTicket(id, request);
        return ResponseEntity.ok("이용권 정보가 수정되었습니다.");
    }

    @Operation(summary = "이용권 상태 변경", description = "정지(STOP), 활성화(ACTIVE) 등을 수행합니다. 변경 시 이력(History)이 남습니다.")
    @PatchMapping("/{id}/status")
    public ResponseEntity<String> updateStatus(
            @Parameter(hidden = true) @RequestHeader("Authorization") String authorization,
            @PathVariable Long id,
            @RequestParam String status
    ) {
        userPassService.updateTicketStatus(id, status);
        return ResponseEntity.ok("상태가 변경되었습니다.");
    }

    @Operation(summary = "이용권 삭제", description = "회원이용권을 삭제(전액 회수 및 DELETED 처리) 수행합니다. 이력이 남습니다.")
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteTicket(
            @Parameter(hidden = true) @RequestHeader("Authorization") String authorization,
            @PathVariable Long id
    ) {
        userPassService.deleteTicket(id);
        return ResponseEntity.ok("이용권이 삭제되었습니다.");
    }
}

