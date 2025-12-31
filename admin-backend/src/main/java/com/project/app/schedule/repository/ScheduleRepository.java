package com.project.app.schedule.repository;

import com.project.app.schedule.entity.Schedule;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface ScheduleRepository extends JpaRepository<Schedule, Long> {

    /**
     * 스케줄이 존재하는 중복 없는 날짜 목록 조회 (달력 활성화용)
     * 취소되지 않은 스케줄만 조회
     */
    @Query("SELECT DISTINCT s.strtDt FROM Schedule s WHERE s.sttsCd != 'CANCEL' ORDER BY s.strtDt ASC")
    List<LocalDate> findDistinctScheduleDates();

    /**
     * 특정 종목(Sport)의 스케줄이 존재하는 날짜 목록 조회 (프론트엔드 날짜 선택기 필터링용)
     * @param sportId 종목 ID
     * @return 해당 종목의 수업이 있는 중복 없는 날짜 목록
     */
    @Query("SELECT DISTINCT s.strtDt FROM Schedule s " +
           "INNER JOIN s.program p " +
           "INNER JOIN p.sport sp " +
           "WHERE sp.sportId = :sportId AND s.sttsCd != 'CANCEL' " +
           "ORDER BY s.strtDt ASC")
    List<LocalDate> findDistinctScheduleDatesBySportId(Long sportId);
}

