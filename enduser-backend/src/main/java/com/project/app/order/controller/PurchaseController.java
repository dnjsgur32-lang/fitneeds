package com.project.app.order.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.project.app.order.dto.PaymentRequestDto;
import com.project.app.order.dto.PurchaseResponseDto;
import com.project.app.order.service.PurchaseService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class PurchaseController {

    private final PurchaseService purchaseService;

    @PostMapping("/orders/purchase")
    public ResponseEntity<PurchaseResponseDto> purchase(@RequestBody PaymentRequestDto req) {
        return ResponseEntity.ok(purchaseService.purchase(req));
    }
}

