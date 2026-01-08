package com.project.app.userpass.dto;

import java.time.LocalDateTime;

import com.project.app.userpass.entity.UserPass;

import lombok.Builder;

@Builder
public record UserPassResponseDto(
	Long userPassId,
	String passStatusCd,
	Integer rmnCnt,
	Long lstProdId,
	LocalDateTime regDt,
	LocalDateTime updDt,
	Long initCnt,
	String userId,
	String userName,
	String email,
	String phoneNumber,
	// cashPoint, gradePoint 필드는 User 엔티티에서 주석 처리됨
	// Integer cashPoint,
	// Integer gradePoint,
	Long sportId,
	String sportNm,
	String sportMemo
) {

	public static UserPassResponseDto from(UserPass userPass) {
		return UserPassResponseDto.builder()
				.userPassId(userPass.getUserPassId())
				.passStatusCd(userPass.getPassStatusCd().name())
				.rmnCnt(userPass.getRmnCnt())
				.lstProdId(userPass.getLstProdId())
				.regDt(userPass.getRegDt())
				.updDt(userPass.getUpdDt())
				.userId(userPass.getUser().getUserId())
				.userName(userPass.getUser().getUserName())
				.email(userPass.getUser().getEmail())
				.phoneNumber(userPass.getUser().getPhoneNumber())
				// .cashPoint(userPass.getUser().getCashPoint()) // 주석 처리됨
				// .gradePoint(userPass.getUser().getGradePoint()) // 주석 처리됨
				.sportId(userPass.getSportType().getSportId())
				.sportNm(userPass.getSportType().getSportNm())
				.sportMemo(userPass.getSportType().getSportMemo())
				.build();
	}

}
