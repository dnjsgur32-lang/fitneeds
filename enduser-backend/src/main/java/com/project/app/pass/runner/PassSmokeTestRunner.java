package com.project.app.pass.runner;

import com.project.app.pass.domain.UserPass;
import com.project.app.pass.service.UserPassService;
import com.project.app.user.entity.User;
import com.project.app.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.List;
//@Component
@RequiredArgsConstructor
public class PassSmokeTestRunner implements CommandLineRunner {

    private final UserPassService userPassService;
    private final UserRepository userRepository;

    @Override
    public void run(String... args) {

        System.out.println("=== [PASS] 서버 실행 시 간단 동작 테스트 시작 ===");

        // 로그인 담당자가 자동 생성하는 테스트 계정 (email 기준)
        String testEmail = "user1@naver.com"; // 🔴 실제 존재하는 이메일로 맞추기

        User user = userRepository.getUserByEmail(testEmail)
                .orElseThrow(() -> new IllegalStateException("테스트 유저 없음: " + testEmail));

        String testUserId = user.getUserId(); // ⭐ UUID (FK 기준값)
        Long testProductId = 1L;
        int initialCount = 5;

        // 1) 이용권 생성
        UserPass created = userPassService.createUserPass(testUserId, testProductId, initialCount);
        System.out.println("생성 완료 userPassId = " + created.getUserPassId());

        // 2) 목록 조회
        List<UserPass> list = userPassService.getUserPasses(testUserId);
        System.out.println("조회 결과 개수 = " + list.size());

        // 3) 1회 사용
        UserPass used = userPassService.useUserPass(created.getUserPassId(), testUserId);
        System.out.println("사용 후 remainingCount = " + used.getRemainingCount());

        System.out.println("=== [PASS] 테스트 끝 ===");
    }
}
