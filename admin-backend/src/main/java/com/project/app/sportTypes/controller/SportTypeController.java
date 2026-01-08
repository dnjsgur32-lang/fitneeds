package com.project.app.sportTypes.controller;

import com.project.app.sportTypes.dto.SportTypeDto.*;
import com.project.app.sportTypes.dto.SportSearchResponse;
import com.project.app.sportTypes.service.SportTypeService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/sport-types")
public class SportTypeController {

    private final SportTypeService sportTypeService;

    @GetMapping
    public List<Resp> list() {
        return sportTypeService.list();
    }

    @PostMapping("/new")
    public Resp create(@RequestBody @Valid CreateReq req) {
        return sportTypeService.create(req);
    }

    @PutMapping("/{id}")
    public Resp update(@PathVariable Long id, @RequestBody @Valid UpdateReq req) {
        return sportTypeService.update(id, req);
    }

    @PatchMapping("/{id}/deactivate")
    public void deactivate(@PathVariable Long id) {
        sportTypeService.deactivate(id);
    }

    // 활성화된 스포츠 타입 목록 조회
    @GetMapping("/sports/active")
    public ResponseEntity<List<SportSearchResponse>> getActiveSports() {
        return ResponseEntity.ok(sportTypeService.getActiveSports());
    }

    // 스포츠명으로 조회
    @GetMapping("/search/{sportNm}")
    public ResponseEntity<SportSearchResponse> findBySportNm(@PathVariable String sportNm) {
        return ResponseEntity.ok(sportTypeService.findBySportNm(sportNm));
    }

    // 스포츠명 검색
    @GetMapping("/search")
    public ResponseEntity<List<SportSearchResponse>> searchBySportNm(@RequestParam String sportNm) {
        return ResponseEntity.ok(sportTypeService.searchBySportNm(sportNm));
    }
}
