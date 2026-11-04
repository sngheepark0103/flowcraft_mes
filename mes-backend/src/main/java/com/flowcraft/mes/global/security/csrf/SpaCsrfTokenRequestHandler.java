package com.flowcraft.mes.global.security.csrf;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.security.web.csrf.CsrfTokenRequestAttributeHandler;
import org.springframework.security.web.csrf.CsrfTokenRequestHandler;
import org.springframework.security.web.csrf.XorCsrfTokenRequestAttributeHandler;
import org.springframework.util.StringUtils;

import java.util.function.Supplier;

/**
 * Spring Security 6.x 공식 권장 SPA용 CSRF 요청 처리기.
 * React 등의 프론트엔드가 X-XSRF-TOKEN 헤더로 원본 토큰을 전달할 때 이를 해석한다.
 */
public final class SpaCsrfTokenRequestHandler extends CsrfTokenRequestAttributeHandler {

    private final CsrfTokenRequestHandler delegate = new XorCsrfTokenRequestAttributeHandler();

    @Override
    public void handle(HttpServletRequest request, HttpServletResponse response, Supplier<CsrfToken> csrfToken) {
        // 응답 렌더링 시 BREACH 공격 방어를 위한 XOR 핸들러 위임
        this.delegate.handle(request, response, csrfToken);
    }

    @Override
    public String resolveCsrfTokenValue(HttpServletRequest request, CsrfToken csrfToken) {
        /*
         * React(Axios)가 헤더(X-XSRF-TOKEN)에 토큰을 포함해 보낸 경우,
         * 쿠키의 원본 토큰 값을 그대로 매핑하여 검증한다.
         */
        if (StringUtils.hasText(request.getHeader(csrfToken.getHeaderName()))) {
            return super.resolveCsrfTokenValue(request, csrfToken);
        }
        // 헤더가 없는 일반 폼 요청인 경우 XOR 복호화 위임
        return this.delegate.resolveCsrfTokenValue(request, csrfToken);
    }
}
