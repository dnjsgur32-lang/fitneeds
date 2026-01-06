package com.project.app.pass.repository;

import com.project.app.pass.domain.PassLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * [PASS]
 * 이용권 로그 조회 전용 Repository
 *  로그 생성은 userpass에서만 수행
 */
@Repository
public interface PassLogRepository extends JpaRepository<PassLog, Long> {

    List<PassLog> findByUserPassId(Long userPassId);

    List<PassLog> findByUserId(String userId);

    List<PassLog> findByUserIdOrderByRegDtDesc(String userId);
}
