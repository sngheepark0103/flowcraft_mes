package com.flowcraft.mes.global.security.csrf;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * 지연 로딩된 CSRF 토큰을 실제로 조회하여
 * 필요한 경우 XSRF-TOKEN 쿠키가 생성되도록 하는 필터.
 */
public class CsrfCookieFilter extends OncePerRequestFilter {

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {

        // request attribute에서 CsrfToken을 꺼내면 지연 로딩이 해제되어 쿠키가 생성됨
        CsrfToken csrfToken = (CsrfToken) request.getAttribute(CsrfToken.class.getName());
        if (csrfToken != null) {
            csrfToken.getToken(); // 토큰 값을 실제로 조회하여 쿠키 발급 트리거
        }

        filterChain.doFilter(request, response);
    }
}
