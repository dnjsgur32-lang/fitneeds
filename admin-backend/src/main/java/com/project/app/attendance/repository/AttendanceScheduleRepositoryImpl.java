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
				    s.schd_id AS schdId,
				    s.user_id AS userId,
				    s.strt_dt AS strtDt,
				    s.strt_tm AS strtTm,
				    s.end_tm AS endTm,
				    b.brch_name AS branchName,
				    p.prog_name AS programName,
				    (SELECT COUNT(*) FROM RESERVATION r WHERE r.schd_id = s.schd_id) AS currentCount,
				    s.max_nop_cnt AS maxCount,
				    s.stts_cd AS sttsCd
				FROM SCHEDULE s
				LEFT JOIN BRANCH b ON s.brch_id = b.brch_id
				LEFT JOIN PROGRAM p ON s.prog_id = p.prog_id
				WHERE s.user_id = ?
				ORDER BY s.strt_dt, s.strt_tm
				""";
				return jdbcTemplate.queryForList(sql, userId);

	}

	public Map<String, Object> findBySchdId(Long schdId) {
		String sql = "SELECT * FROM SCHEDULE WHERE schd_id = ?";
		List<Map<String, Object>> results = jdbcTemplate.queryForList(sql, schdId);
		return results.isEmpty() ? null : results.get(0);
	}
}
