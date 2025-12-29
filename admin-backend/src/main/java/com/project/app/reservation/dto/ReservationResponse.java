package com.project.app.reservation.dto;

import com.project.app.reservation.entity.Reservation;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

public record ReservationResponse(
        Long rsvId,
        String memberName,
        String sportName,
        Long schdId,
        LocalDate rsvDt,
        LocalTime rsvTime,
        String sttsCd,
        String cnclRsn,
        String updId,
        LocalDateTime regDt,
        LocalDateTime updDt
) {
    public static ReservationResponse from(Reservation r) {
        return new ReservationResponse(
                r.getRsvId(),
                r.getUser().getUserName(),
                // Schedule -> Program -> SportType 순으로 접근할 경우
                r.getSchedule().getProgram().getSport().getSportNm(),
                r.getSchedule().getSchdId(),
                r.getRsvDt(),
                r.getRsvTime(),
                r.getSttsCd(),
                r.getCnclRsn(),
                r.getUpdId(),
                r.getRegDt(),
                r.getUpdDt()
        );
    }
}
