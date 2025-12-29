package com.project.app.config.util;

import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

@Configuration
@EnableJpaAuditing // 설정을 독립적으로 관리
public class JpaAuditConfig {
    // 필요한 경우 AuditorAware(등록자/수정자 자동 주입) 빈도 여기서 정의
}