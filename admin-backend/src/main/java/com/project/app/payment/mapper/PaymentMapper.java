package com.project.app.payment.mapper;

import com.project.app.payment.dto.PaymentListResponse;
import com.project.app.payment.dto.PaymentSearchDto;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface PaymentMapper {
    // 조건에 맞는 결제 목록 조회
    List<PaymentListResponse> selectPaymentList(PaymentSearchDto searchDto);

    // 페이징을 위한 전체 개수 조회
    int countPaymentList(PaymentSearchDto searchDto);
}