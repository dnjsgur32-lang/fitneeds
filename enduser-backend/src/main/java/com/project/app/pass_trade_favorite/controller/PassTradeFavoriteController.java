package com.project.app.pass_trade_favorite.controller;

import com.project.app.pass_trade_favorite.dto.PassTradeFavoriteRequest;
import com.project.app.pass_trade_favorite.dto.PassTradeFavoriteResponse;
import com.project.app.pass_trade_favorite.service.PassTradeFavoriteService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

// 거래 게시글 즐겨찾기 컨트롤러
// 즐겨찾기 추가/해제/조회 API 제공
// pass_trade와 독립적으로 운영되는 부가 기능
@RestController
@RequestMapping("/api/pass-trade-favorite")
@RequiredArgsConstructor
public class PassTradeFavoriteController {

    private final PassTradeFavoriteService favoriteService;

    // 즐겨찾기 추가
    @PostMapping
    public ResponseEntity<PassTradeFavoriteResponse> addFavorite(
            @RequestHeader("X-User-Id") String userId,
            @RequestBody PassTradeFavoriteRequest request) {
        
        try {
            PassTradeFavoriteResponse response = favoriteService.addFavorite(userId, request.getPostId());
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    // 즐겨찾기 해제
    @DeleteMapping("/{postId}")
    public ResponseEntity<Void> removeFavorite(
            @RequestHeader("X-User-Id") String userId,
            @PathVariable Long postId) {
        
        try {
            favoriteService.removeFavorite(userId, postId);
            return ResponseEntity.ok().build();
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }

    // 내 즐겨찾기 목록 조회
    @GetMapping
    public ResponseEntity<List<PassTradeFavoriteResponse>> getFavorites(
            @RequestHeader("X-User-Id") String userId) {
        
        List<PassTradeFavoriteResponse> favorites = favoriteService.getFavorites(userId);
        return ResponseEntity.ok(favorites);
    }

    // 특정 게시글 즐겨찾기 여부 확인
    @GetMapping("/{postId}")
    public ResponseEntity<PassTradeFavoriteResponse> isFavorite(
            @RequestHeader("X-User-Id") String userId,
            @PathVariable Long postId) {
        
        return favoriteService.isFavorite(userId, postId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
}