package com.project.app.pass.runner;

import com.project.app.pass.domain.UserPass;
import com.project.app.pass.service.UserPassService;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.List;

@Component // 스프링이 자동으로 실행 대상(CommandLineRunner)으로 등록
@RequiredArgsConstructor
public class PassSmokeTestRunner implements CommandLineRunner {

    private final UserPassService userPassService;

    @Override
    public void run(String... args) throws Exception {
        // 서버 켜지면 여기 코드가 자동으로 1번 실행됨

        String testUserId = "user1";   // 테스트할 userId (DB에 존재해야 조회 가능)
        Long testProductId = 1L;       // 테스트할 productId
        int initialCount = 5;

        System.out.println("=== [PASS] 서버 실행 시 간단 동작 테스트 시작 ===");

        // 1) 이용권 생성(구매) 테스트
        UserPass created = userPassService.createUserPass(testUserId, testProductId, initialCount);
        System.out.println("생성 완료 userPassId = " + created.getUserPassId());

        // 2) 목록 조회 테스트
        List<UserPass> list = userPassService.getUserPasses(testUserId);
        System.out.println("조회 결과 개수 = " + list.size());

        // 3) 1회 사용 테스트
        UserPass used = userPassService.useUserPass(created.getUserPassId(), testUserId);
        System.out.println("사용 후 remainingCount = " + used.getRemainingCount());

        System.out.println("=== [PASS] 테스트 끝 ===");
    }
}
