package com.project.app.attendance.repository;

import java.util.List;
import java.util.Map;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import lombok.RequiredArgsConstructor;

@Repository
@RequiredArgsConstructor
public class AttendanceScheduleRepositoryImpl {

    private final JdbcTemplate jdbcTemplate;

    public List<Map<String, Object>> findByUserId(String userId) {
        String sql = """
            SELECT
                schd_id AS schdId,
                user_id AS userId,
                strt_dt AS strtDt,
                strt_tm AS strtTm,
                stts_cd AS sttsCd
            FROM SCHEDULE
            WHERE user_id = ?
            AND stts_cd = 'ACTIVE'
            ORDER BY strt_dt, strt_tm
        """;
        return jdbcTemplate.queryForList(sql, userId);
    }

    public Map<String, Object> findBySchdId(Long schdId) {
        String sql = "SELECT * FROM SCHEDULE WHERE schd_id = ?";
        List<Map<String, Object>> results = jdbcTemplate.queryForList(sql, schdId);
        return results.isEmpty() ? null : results.get(0);
    }
}
