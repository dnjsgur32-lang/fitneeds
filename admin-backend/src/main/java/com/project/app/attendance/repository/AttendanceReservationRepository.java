package com.project.app.attendance.repository;

import java.util.List;
import java.util.Map;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import lombok.RequiredArgsConstructor;

@Repository
@RequiredArgsConstructor
public class AttendanceReservationRepository {

    private final JdbcTemplate jdbcTemplate;

    public List<Map<String, Object>> findReservationsBySchdId(Long schdId) {
        String sql = """
            SELECT r.rsv_id, r.user_id, u.user_name, u.phone_number,
                   r.stts_cd, r.rsv_dt, r.rsv_time, r.schd_id
            FROM RESERVATION r
            JOIN USERS u ON r.user_id = u.user_id
            WHERE r.schd_id = ?
        """;
        return jdbcTemplate.queryForList(sql, schdId);
    }

    public void updateStatus(Long rsvId, String sttsCd) {
        String sql = "UPDATE RESERVATION SET stts_cd = ? WHERE rsv_id = ?";
        jdbcTemplate.update(sql, sttsCd, rsvId);
    }
}
