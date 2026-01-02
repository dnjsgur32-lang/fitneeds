package com.project.app.schedule.mapper;

import com.project.app.schedule.dto.ScheduleResponse;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDate;
import java.util.List;

@Mapper
public interface ScheduleMapper {

    /**
     * 특정 날짜의 스케줄 목록 조회 (프로그램명, 강사명 포함)
     *
     * @param date 조회할 날짜
     * @return 스케줄 응답 목록
     */
    List<ScheduleResponse> selectSchedulesByDate(@Param("date") LocalDate date);

    List<LocalDate> selectDistinctScheduleDates();

    List<LocalDate> selectDistinctScheduleDatesBySportId(@Param("sportId") Long sportId);
}
