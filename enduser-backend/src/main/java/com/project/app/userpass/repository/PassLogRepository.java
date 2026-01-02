package com.project.app.userpass.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.project.app.userpass.entity.PassLog;

@Repository
public interface PassLogRepository extends JpaRepository<PassLog, Long> {
    List<PassLog> findTop5ByUserPass_UserPassIdOrderByRegDtDesc(Long userPassId);
}

