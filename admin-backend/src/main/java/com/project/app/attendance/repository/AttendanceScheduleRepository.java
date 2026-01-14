package com.project.app.attendance.repository;

import java.util.List;
import java.util.Map;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;



// AttendanceService.getMySchedules()에서 스케줄 목록 조회

@Repository
public interface AttendanceScheduleRepository {

    @Query(value = """
        SELECT
            s.schd_id AS schdId,
            s.user_id AS userId,
            s.strt_dt AS strtDt,
            s.strt_tm AS strtTm,
            s.stts_cd AS sttsCd
        FROM SCHEDULE s
        WHERE s.user_id = :userId
        AND s.stts_cd = 'ACTIVE'
        ORDER BY s.strt_dt, s.strt_tm
    """, nativeQuery = true)
    List<AttendanceScheduleView> findByUserId(
            @Param("userId") String userId
    );

    @Query(value = "SELECT * FROM SCHEDULE WHERE schd_id = :schdId", nativeQuery = true)
    Map<String, Object> findBySchdId(@Param("schdId") Long schdId);
}


