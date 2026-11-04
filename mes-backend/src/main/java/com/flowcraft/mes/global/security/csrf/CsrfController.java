package com.flowcraft.mes.global.security.csrf;

import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * SPA(React)가 로그인 전 및 세션 갱신 시 CSRF 토큰을 안전하게 획득하기 위한 엔드포인트.
 */
@RestController
@RequestMapping("/api/v1/auth")
public class CsrfController {

    /**
     * 현재 요청에 바인딩된 CSRF 토큰을 반환한다.
     * <p>
     * 이 엔드포인트를 호출하면:
     * 1. 응답 바디로 CsrfToken(헤더명, 파라미터명, 토큰값)이 반환된다.
     * 2. 동시에 CookieCsrfTokenRepository에 의해 'XSRF-TOKEN' 쿠키가 브라우저에 저장된다.
     * </p>
     *
     * @param token 스프링 시큐리티가 주입해 주는 현재 CSRF 토큰
     * @return CSRF 토큰 정보
     */
    @GetMapping("/csrf")
    public CsrfToken csrf(CsrfToken token) {
        return token;
    }
}
