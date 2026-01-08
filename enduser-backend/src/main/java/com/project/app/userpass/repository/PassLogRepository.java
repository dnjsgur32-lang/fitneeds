package com.project.app.userpass.repository;

import com.project.app.userpass.entity.PassLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PassLogRepository extends JpaRepository<PassLog, Long> {
}


