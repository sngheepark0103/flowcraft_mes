package com.flowcraft.mes.global.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * [학습 포인트 - CORS 및 MVC 설정]
 * React 프론트엔드(localhost:5173)에서 오는 REST API 요청을 브라우저 보안 정책(CORS) 오류 없이 허용합니다.
 */
@Configuration
@EnableJpaAuditing // BaseTimeEntity의 생성일/수정일 자동 주입 활성화
public class WebMvcConfig implements WebMvcConfigurer {

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/api/**")
                .allowedOrigins("http://localhost:5173", "http://127.0.0.1:5173")
                .allowedMethods("GET", "POST", "PUT", "DELETE", "PATCH", "OPTIONS")
                .allowedHeaders("*")
                .allowCredentials(true)
                .maxAge(3600);
    }
}
