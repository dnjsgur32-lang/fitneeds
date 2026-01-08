package com.project.app.program.repository;

import com.project.app.program.entity.Program;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ProgramRepository extends JpaRepository<Program, Long> {
    // 필요한 경우 추가 쿼리 메서드 작성
}

