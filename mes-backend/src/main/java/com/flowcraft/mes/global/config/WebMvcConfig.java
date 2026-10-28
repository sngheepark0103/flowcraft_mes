package com.flowcraft.mes.global.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Spring MVC 전역 웹 설정 및 JPA Auditing 활성화 클래스.
 *
 * <p>보안 및 연동 정책:</p>
 * <ul>
 *   <li><b>CORS 화이트리스트 정책:</b> 무분별한 와일드카드(*) 허용을 차단하고, 인가된 프론트엔드 출처(Vite Dev Server)만 명시적 허용</li>
 *   <li><b>인증 정보 연동:</b> {@code allowCredentials(true)}를 활성화하여 향후 HttpOnly 세션/JWT 쿠키 전송 허용</li>
 *   <li><b>프리플라이트(Preflight) 최적화:</b> OPTIONS 사전 요청 결과를 1시간({@code maxAge 3600s}) 동안 브라우저에 캐싱하여 네트워크 트래픽 절감</li>
 *   <li><b>JPA Auditing 활성화:</b> {@link EnableJpaAuditing} 선언으로 공통 감사 엔티티({@code BaseTimeEntity})의 일시 자동 기록 활성화</li>
 * </ul>
 */
@Configuration
@EnableJpaAuditing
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
