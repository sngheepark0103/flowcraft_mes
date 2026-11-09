package com.flowcraft.mes.global.security.csrf;

import com.flowcraft.mes.global.common.ApiResponse;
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
     * CSRF 토큰 발급 트리거.
     * <p>
     * token.getToken()을 호출하여 지연 로딩된 CsrfToken을 활성화하고 브라우저에 'XSRF-TOKEN' 쿠키를 발급한다.
     * 프론트엔드는 document.cookie를 통해 쿠키를 직접 읽어 사용하므로 응답 바디에는 토큰을 노출하지 않는다.
     * </p>
     */
    @GetMapping("/csrf")
    public ApiResponse<Void> csrf(CsrfToken token) {
        // 지연 로딩 해제 -> Set-Cookie: XSRF-TOKEN 쿠키 생성 트리거
        token.getToken();

        return ApiResponse.success("CSRF 토큰이 정상적으로 발급되었습니다.", null);
    }
}
