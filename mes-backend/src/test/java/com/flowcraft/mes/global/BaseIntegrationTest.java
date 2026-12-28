package com.flowcraft.mes.global;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.flowcraft.mes.domain.user.dto.LoginRequest;
import com.flowcraft.mes.domain.user.entity.Role;
import com.flowcraft.mes.global.security.jwt.JwtProvider;
import jakarta.servlet.http.Cookie;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.cookie;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * 모든 도메인 통합 테스트(Integration Test)의 표준 인프라를 제공하는 추상 베이스 클래스.
 *
 * <p>엔터프라이즈 아키텍처 원칙:</p>
 * <ul>
 *     <li><b>테스트 데이터 격리(Isolation):</b> {@link Transactional}을 통해 각 테스트 종료 후 DB 자동 롤백 보장</li>
 *     <li><b>속도 최적화(Fast-Track Auth):</b> 재고/생산 등 타 도메인 테스트 시 HTTP 로그인 없이 0.001초만에 JWT 쿠키 생성({@link #createAdminAuthCookie})</li>
 *     <li><b>실제 HTTP E2E 검증 지원:</b> 인증 도메인 자체 검증을 위한 실제 HTTP 로그인 헬퍼({@link #loginAsAdminHttp}) 병행 제공</li>
 *     <li><b>CSRF 및 거버넌스 상수:</b> XSRF-TOKEN 이중 제출 쿠키 및 헤더 규격 완비</li>
 * </ul>
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("dev")
@Transactional // 각 테스트 종료 시 DB를 롤백하여 다음 테스트에 데이터 오염 방지
public abstract class BaseIntegrationTest {

    // 테스트 시드 계정 거버넌스 상수 (DataInitializer와 일치)
    public static final String ADMIN_WORKER_ID = "EMP-9612";
    public static final String WORKER_WORKER_ID = "EMP-1001";
    public static final String DEFAULT_PASSWORD = "1234";
    public static final String PLANT_ULSAN = "PLANT-ULSAN";
    public static final String PLANT_CHANGWON = "PLANT-CHANGWON";

    // CSRF 및 쿠키 거버넌스 상수
    public static final String CSRF_HEADER_NAME = "X-XSRF-TOKEN";
    public static final String CSRF_COOKIE_NAME = "XSRF-TOKEN";
    public static final String ACCESS_TOKEN_COOKIE_NAME = "access_token";

    @Autowired
    protected MockMvc mockMvc; // 가짜 브라우저 역할을 하는 스프링의 HTTP 모의 호출 객체

    @Autowired
    protected ObjectMapper objectMapper; // Java 객체 <-> JSON 변환기

    @Autowired
    protected JwtProvider jwtProvider; // JWT 토큰 발급 및 서명 검증 유틸

    // application-dev.yml에 정의된 진짜 서버 비밀키를 안전하게 주입받음
    @Value("${jwt.secret}")
    private String jwtSecretKey;

    // =========================================================================
    // 1. [Fast-Track] 인메모리 인증 쿠키 프로비저닝 (타 도메인 격리 테스트용)
    // =========================================================================

    /**
     * HTTP 왕복 통신 및 BCrypt 암호화 연산 오버헤드(평균 100ms)를 배제하고,
     * 인메모리 암호화 서명 연산(Sub-millisecond)을 통해 관리자(ROLE_ADMIN) 인증 쿠키를 즉시 생성한다.
     *
     * <p>성능 및 설계 원칙:</p>
     * <ul>
     *   <li><b>도메인 격리(Domain Isolation):</b> 재고/생산 등 타 도메인 검증 시 인증 계층의 I/O 부하를 분리</li>
     *   <li><b>빠른 피드백 루프(Fast Feedback):</b> 대규모 테스트 스위트 실행 시 CI/CD 빌드 시간 단축 보장</li>
     * </ul>
     *
     * @return 유효한 관리자 서명이 포함된 access_token HttpOnly 쿠키
     */
    protected Cookie createAdminAuthCookie() {
        return createAuthCookie(ADMIN_WORKER_ID, Role.ROLE_ADMIN.name(), PLANT_ULSAN);
    }

    protected Cookie createdAdminAuthCookie() {
        return createAdminAuthCookie();
    }

    /**
     * HTTP 통신 및 인증 부하 없이 현장 작업자(ROLE_WORKER) 권한의 access_token 쿠키를 인메모리에서 생성한다.
     *
     * @return 유효한 현장 작업자 서명이 포함된 access_token HttpOnly 쿠키
     */
    protected Cookie createWorkerAuthCookie() {
        return createAuthCookie(WORKER_WORKER_ID, Role.ROLE_WORKER.name(), PLANT_CHANGWON);
    }

    protected Cookie createdWorkerAuthCookie() {
        return createWorkerAuthCookie();
    }

    /**
     * 만료된(Expired) JWT를 탑재한 access_token 쿠키를 생성한다. (AUTH-013 만료 검증용)
     * 진짜 서버 비밀키로 서명하되, 만료 시간(expiration)만 과거로 조작하여 ExpiredJwtException 유발
     */
    protected Cookie createExpiredAuthCookie() {
        long pastTime = System.currentTimeMillis() - 10000; // 10초 전에 이미 만료된 과거 시점
        java.security.Key key = io.jsonwebtoken.security.Keys.hmacShaKeyFor(
                io.jsonwebtoken.io.Decoders.BASE64.decode(jwtSecretKey));
        String expiredToken = io.jsonwebtoken.Jwts.builder()
                .subject(ADMIN_WORKER_ID)
                .claim("role", Role.ROLE_ADMIN.name())
                .claim("plantCode", PLANT_ULSAN)
                .issuedAt(new java.util.Date(pastTime - 10000))
                .expiration(new java.util.Date(pastTime)) // 만료 시간이 과거
                .signWith(key)
                .compact();
        Cookie cookie = new Cookie(ACCESS_TOKEN_COOKIE_NAME, expiredToken);
        cookie.setPath("/");
        cookie.setHttpOnly(true);
        return cookie;
    }

    /**
     * 주어진 사번, 권한, 사업장 코드를 클레임으로 탑재한 Mock JWT 쿠키를 직접 발급한다.
     */
    protected Cookie createAuthCookie(String workerId, String role, String plantCode) {
        String token = jwtProvider.generateToken(workerId, role, plantCode);
        Cookie cookie = new Cookie(ACCESS_TOKEN_COOKIE_NAME, token);
        cookie.setPath("/");
        cookie.setHttpOnly(true);
        return cookie;
    }

    // =========================================================================
    // 2. [E2E HTTP] 실제 HTTP 엔드투엔드 로그인 헬퍼 (실제 로그인 플로우 검증용)
    // =========================================================================

    /**
     * CSRF 방어를 위한 XSRF-TOKEN 쿠키를 GET /api/v1/auth/csrf 로부터 단독 발급받는다.
     */
    protected Cookie obtainXsrfCookie() throws Exception {
        MvcResult result = mockMvc.perform(get("/api/v1/auth/csrf"))
                .andExpect(status().isOk())
                .andReturn();
        return result.getResponse().getCookie(CSRF_COOKIE_NAME);
    }

    /**
     * 실제 HTTP POST /api/v1/auth/login 엔드포인트를 호출하여 관리자 access_token 쿠키를 획득한다.
     */
    protected Cookie loginAsAdminHttp() throws Exception {
        return loginAndGetAccessTokenHttp(ADMIN_WORKER_ID, DEFAULT_PASSWORD);
    }

    /**
     * 실제 HTTP POST /api/v1/auth/login 엔드포인트를 호출하여 작업자 access_token 쿠키를 획득한다.
     */
    protected Cookie loginAsWorkerHttp() throws Exception {
        return loginAndGetAccessTokenHttp(WORKER_WORKER_ID, DEFAULT_PASSWORD);
    }

    /**
     * 실제 HTTP 요청을 보내서 access_token 쿠키를 정상적으로 발급받아 반환하는 공통 E2E 메서드
     */
    protected Cookie loginAndGetAccessTokenHttp(String workerId, String password) throws Exception {
        // 1. CSRF 쿠키 발급
        Cookie xsrfCookie = obtainXsrfCookie();
        String xsrfToken = (xsrfCookie != null) ? xsrfCookie.getValue() : "";

        // 2. 요청 DTO 생성
        LoginRequest request = new LoginRequest(workerId, password);

        // 3. 실제 HTTP POST /api/v1/auth/login 요청 체이닝
        MvcResult loginResult = mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .characterEncoding(StandardCharsets.UTF_8.name())
                        .cookie(xsrfCookie)                         // XSRF-TOKEN 쿠키
                        .header(CSRF_HEADER_NAME, xsrfToken)        // X-XSRF-TOKEN 헤더
                        .content(objectMapper.writeValueAsString(request))) // JSON 바디
                .andExpect(status().isOk())
                .andExpect(cookie().exists(ACCESS_TOKEN_COOKIE_NAME)) // access_token 쿠키가 구워졌는지 확인
                .andReturn();

        // 4. 응답 쿠키에서 access_token을 꺼내서 반환
        Cookie accessTokenCookie = loginResult.getResponse().getCookie(ACCESS_TOKEN_COOKIE_NAME);
        if (accessTokenCookie == null) {
            throw new IllegalStateException("로그인 응답에 access_token 쿠키가 존재하지 않습니다.");
        }

        return accessTokenCookie;
    }
}