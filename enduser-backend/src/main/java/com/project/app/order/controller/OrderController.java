package com.project.app.order.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.project.app.order.dto.PaymentRequestDto;
import com.project.app.order.dto.PaymentResponseDto;
import com.project.app.order.service.OrderService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    @PostMapping("/orders")
    public ResponseEntity<PaymentResponseDto> createOrder(@RequestBody PaymentRequestDto req) {
        return ResponseEntity.ok(orderService.createOrder(req));
    }
}

