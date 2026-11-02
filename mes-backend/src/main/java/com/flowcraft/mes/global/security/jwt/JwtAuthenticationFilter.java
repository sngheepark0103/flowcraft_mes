package com.flowcraft.mes.global.security.jwt;

import com.flowcraft.mes.global.security.service.CustomUserDetailsService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * 모든 HTTP 요청에 대해 1회 실행되며, JWT 토큰의 유효성을 검증하고 SecurityContext에 인증 정보를 등록하는 서블릿 필터.
 *
 * <p>보안 및 아키텍처 설계 원칙:</p>
 * <ul>
 *   <li><b>다중 토큰 전송 채널 지원:</b> 모바일/외부 API 통신용 {@code Authorization: Bearer <token>} 헤더뿐만 아니라,
 *       브라우저 XSS 방어를 위한 {@code HttpOnly Cookie(access_token)}에서도 토큰을 안전하게 추출 지원</li>
 *   <li><b>무상태(Stateless) 인증:</b> 세션을 생성하지 않고 매 요청마다 JWT 토큰을 검증하여 SecurityContext에 1회성 인증 객체 주입</li>
 *   <li><b>방어적 예외 격리:</b> 토큰 위변조 또는 만료 시 예외를 컨트롤러로 전파하여 500 에러를 유발하지 않고,
 *       SecurityContext를 비워 둔 채 필터 체인을 속행하여 표준 인증 실패(401 Unauthorized) 핸들러로 이관</li>
 * </ul>
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private static final String AUTHORIZATION_HEADER = "Authorization";
    private static final String BEARER_PREFIX = "Bearer ";
    private static final String COOKIE_TOKEN_NAME = "access_token";

    private final JwtProvider jwtProvider;
    private final CustomUserDetailsService userDetailsService;

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {

        String token = resolveToken(request);

        if (StringUtils.hasText(token) && jwtProvider.validateToken(token)) {
            String workerId = jwtProvider.getWorkerId(token);

            UserDetails userDetails = userDetailsService.loadUserByUsername(workerId);

            UsernamePasswordAuthenticationToken authentication =
                    new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities());

            authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));

            SecurityContextHolder.getContext().setAuthentication(authentication);
            log.debug("SecurityContext에 인증 정보 저장 완료 - 사번: {}", workerId);
        }

        filterChain.doFilter(request, response);
    }

    /**
     * HTTP 요청 헤더(Authorization) 또는 쿠키(access_token)에서 JWT 토큰 문자열을 추출한다.
     */
    private String resolveToken(HttpServletRequest request) {
        // 1. Authorization: Bearer <token> 헤더 검사
        String bearerToken = request.getHeader(AUTHORIZATION_HEADER);
        if (StringUtils.hasText(bearerToken) && bearerToken.startsWith(BEARER_PREFIX)) {
            return bearerToken.substring(BEARER_PREFIX.length());
        }

        // 2. HttpOnly 쿠키 검사 (브라우저 SPA 환경 지원)
        Cookie[] cookies = request.getCookies();
        if (cookies != null) {
            for (Cookie cookie : cookies) {
                if (COOKIE_TOKEN_NAME.equals(cookie.getName())) {
                    return cookie.getValue();
                }
            }
        }

        return null;
    }
}
