package com.project.app.userpass.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.project.app.userpass.entity.UserPass;

@Repository
public interface UserPassRepository extends JpaRepository<UserPass, Long> {

	List<UserPass> findByUser_UserId(String userId);

	// 추가: 특정 사용자와 종목에 해당하는 이용권 조회 (중복 생성 방지/업데이트용)
	Optional<UserPass> findByUser_UserIdAndSportType_SportId(String userId, Long sportId);
}
