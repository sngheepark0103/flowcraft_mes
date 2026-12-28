package com.flowcraft.mes.domain.user;

import com.flowcraft.mes.domain.user.dto.LoginRequest;
import com.flowcraft.mes.global.BaseIntegrationTest;
import jakarta.servlet.http.Cookie;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;

import java.nio.charset.StandardCharsets;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * 사용자 인증(Authentication), HttpOnly JWT 세션 및 CSRF 방어 체계를 전수 검증하는 E2E 통합 테스트.
 *
 * <p>검증 명세: {@code docs/testing/authentication-test-cases.md} (AUTH-001 ~ AUTH-018 전수 자동화)</p>
 */
@DisplayName("[보안 통합 QA] 인증 및 세션 복원 E2E 자동화 전수 검증 (AUTH-001 ~ AUTH-018)")
class AuthenticationIntegrationTest extends BaseIntegrationTest {

    // =========================================================================
    // 1. CSRF 토큰 발급 및 거버넌스 검증 (AUTH-001, AUTH-008, AUTH-009, AUTH-015)
    // =========================================================================
    @Nested
    @DisplayName("1. CSRF 토큰 발급 및 거버넌스 검증")
    class CsrfGovernanceTests {

        @Test
        @DisplayName("AUTH-001: 비로그인 상태에서 CSRF 토큰 정상 발급 및 쿠키 설정 확인")
        void auth001_getCsrfToken_success() throws Exception {
            mockMvc.perform(get("/api/v1/auth/csrf"))
                    .andExpect(status().isOk())
                    .andExpect(cookie().exists(CSRF_COOKIE_NAME))
                    .andExpect(cookie().httpOnly(CSRF_COOKIE_NAME, false)) // 프론트 JS 판독 허용 확인
                    .andExpect(jsonPath("$.success").value(true));
        }

        @Test
        @DisplayName("AUTH-008: CSRF 토큰 누락 시 로그인 요청 403 Forbidden 차단 (Login CSRF 방어)")
        void auth008_login_withoutCsrf_forbidden() throws Exception {
            LoginRequest request = new LoginRequest(ADMIN_WORKER_ID, DEFAULT_PASSWORD);

            mockMvc.perform(post("/api/v1/auth/login")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isForbidden());
        }

        @Test
        @DisplayName("AUTH-009: 위조/변조된 CSRF 토큰으로 로그인 시도 시 403 Forbidden 차단")
        void auth009_login_withForgedCsrf_forbidden() throws Exception {
            Cookie xsrfCookie = obtainXsrfCookie();
            LoginRequest request = new LoginRequest(ADMIN_WORKER_ID, DEFAULT_PASSWORD);

            mockMvc.perform(post("/api/v1/auth/login")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request))
                            .cookie(xsrfCookie)
                            .header(CSRF_HEADER_NAME, "forged-fake-csrf-token-value")) // 위조 토큰 헤더
                    .andExpect(status().isForbidden());
        }

        @Test
        @DisplayName("AUTH-015: 로그인 상태라도 CSRF 토큰 없이 상태 변경(POST) 요청 시 403 Forbidden 차단")
        void auth015_authenticatedPost_withoutCsrf_forbidden() throws Exception {
            Cookie adminCookie = createAdminAuthCookie();

            // 유효한 JWT가 있어도 CSRF 헤더가 없으면 403 차단
            mockMvc.perform(post("/api/v1/inventories/1/receive")
                            .contentType(MediaType.APPLICATION_JSON)
                            .cookie(adminCookie)
                            .content("{\"quantity\": 10.0, \"referenceNo\": \"TEST-REC\"}"))
                    .andExpect(status().isForbidden());
        }
    }

    // =========================================================================
    // 2. 로그인 보안 및 입력값 검증 (AUTH-002 ~ AUTH-007)
    // =========================================================================
    @Nested
    @DisplayName("2. 로그인 보안 및 입력값 검증")
    class LoginSecurityTests {

        @Test
        @DisplayName("AUTH-002~004: 정상 로그인 시 HttpOnly JWT 쿠키 발급 및 본문 토큰 미노출(XSS 방어)")
        void auth002_to_004_login_success() throws Exception {
            Cookie xsrfCookie = obtainXsrfCookie();
            LoginRequest request = new LoginRequest(ADMIN_WORKER_ID, DEFAULT_PASSWORD);

            mockMvc.perform(post("/api/v1/auth/login")
                            .contentType(MediaType.APPLICATION_JSON)
                            .characterEncoding(StandardCharsets.UTF_8)
                            .content(objectMapper.writeValueAsString(request))
                            .cookie(xsrfCookie)
                            .header(CSRF_HEADER_NAME, xsrfCookie.getValue()))
                    .andExpect(status().isOk())
                    .andExpect(cookie().exists(ACCESS_TOKEN_COOKIE_NAME))
                    .andExpect(cookie().httpOnly(ACCESS_TOKEN_COOKIE_NAME, true)) // XSS 방어
                    .andExpect(cookie().path(ACCESS_TOKEN_COOKIE_NAME, "/"))
                    .andExpect(jsonPath("$.data.workerId").value(ADMIN_WORKER_ID))
                    .andExpect(jsonPath("$.data.role").value("ROLE_ADMIN"))
                    .andExpect(jsonPath("$.data.plantCode").value(PLANT_ULSAN))
                    .andExpect(jsonPath("$.data.token").doesNotExist()); // 본문에 토큰 절대 미노출
        }

        @Test
        @DisplayName("AUTH-005: 비밀번호 불일치 시 401 Unauthorized 거부")
        void auth005_login_wrongPassword_fail() throws Exception {
            Cookie xsrfCookie = obtainXsrfCookie();
            LoginRequest request = new LoginRequest(ADMIN_WORKER_ID, "wrong-password");

            mockMvc.perform(post("/api/v1/auth/login")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request))
                            .cookie(xsrfCookie)
                            .header(CSRF_HEADER_NAME, xsrfCookie.getValue()))
                    .andExpect(status().isUnauthorized())
                    .andExpect(cookie().doesNotExist(ACCESS_TOKEN_COOKIE_NAME));
        }

        @Test
        @DisplayName("AUTH-006: 존재하지 않는 사번 입력 시 계정 열거 방지 및 401 Unauthorized 거부")
        void auth006_login_nonExistentWorker_fail() throws Exception {
            Cookie xsrfCookie = obtainXsrfCookie();
            LoginRequest request = new LoginRequest("EMP-9999", "1234");

            mockMvc.perform(post("/api/v1/auth/login")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request))
                            .cookie(xsrfCookie)
                            .header(CSRF_HEADER_NAME, xsrfCookie.getValue()))
                    .andExpect(status().isUnauthorized())
                    .andExpect(cookie().doesNotExist(ACCESS_TOKEN_COOKIE_NAME));
        }

        @Test
        @DisplayName("AUTH-007: 필수값(사번/비밀번호) 누락 시 Bean Validation 400 Bad Request 차단")
        void auth007_login_blankFields_badRequest() throws Exception {
            Cookie xsrfCookie = obtainXsrfCookie();
            LoginRequest request = new LoginRequest("", "");

            mockMvc.perform(post("/api/v1/auth/login")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request))
                            .cookie(xsrfCookie)
                            .header(CSRF_HEADER_NAME, xsrfCookie.getValue()))
                    .andExpect(status().isBadRequest());
        }
    }

    // =========================================================================
    // 3. 보호된 API 접근 및 토큰 위변조 방어 (AUTH-010 ~ AUTH-014)
    // =========================================================================
    @Nested
    @DisplayName("3. 보호된 API 접근 및 토큰 위변조 방어")
    class ProtectedApiTests {

        @Test
        @DisplayName("AUTH-010 & Session: 유효한 access_token 쿠키로 GET /auth/me 세션 정상 복원")
        void auth010_getMe_withValidCookie_success() throws Exception {
            Cookie adminAuthCookie = loginAsAdminHttp();

            mockMvc.perform(get("/api/v1/auth/me")
                            .cookie(adminAuthCookie))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.data.workerId").value(ADMIN_WORKER_ID))
                    .andExpect(jsonPath("$.data.role").value("ROLE_ADMIN"));
        }

        @Test
        @DisplayName("AUTH-011: 토큰 없이 보호된 API 접근 시 401 Unauthorized 차단")
        void auth011_accessProtectedApi_withoutToken_unauthorized() throws Exception {
            mockMvc.perform(get("/api/v1/inventories"))
                    .andExpect(status().isUnauthorized());
        }

        @Test
        @DisplayName("AUTH-012: 위조/변조된 서명의 JWT 쿠키로 접근 시 401 Unauthorized 차단")
        void auth012_accessWithForgedToken_unauthorized() throws Exception {
            // 1. 유효한 정상 관리자 토큰 발급
            Cookie validCookie = createAdminAuthCookie();
            String validToken = validCookie.getValue();

            // 2. Header와 Payload는 온전히 보존하고, 마지막 서명(Signature)만 고의로 변조
            int lastDotIndex = validToken.lastIndexOf('.');
            String tamperedSignatureToken = validToken.substring(0, lastDotIndex + 1) +
                    "TAMPERED_FAKE_SIGNATURE";

            Cookie forgedCookie = new Cookie(ACCESS_TOKEN_COOKIE_NAME, tamperedSignatureToken );
            forgedCookie.setPath("/");

            // 3. 서명 검증(SignatureException) 실패로 인한 401 차단 확인
            mockMvc.perform(get("/api/v1/inventories")
                            .cookie(forgedCookie))
                    .andExpect(status().isUnauthorized());
        }

        @Test
        @DisplayName("AUTH-013: 유효기간이 만료된(Expired) JWT 쿠키로 접근 시 401 Unauthorized 차단")
        void auth013_accessWithExpiredToken_unauthorized() throws Exception {
            // 부모 클래스의 createExpiredAuthCookie()로 만료된 토큰 획득
            Cookie expiredCookie = createExpiredAuthCookie();

            mockMvc.perform(get("/api/v1/inventories")
                            .cookie(expiredCookie))
                    .andExpect(status().isUnauthorized());
        }

        @Test
        @DisplayName("AUTH-014: 헤더에 Bearer undefined가 있어도 정상 쿠키가 있으면 인증 통과 (쿠키 폴백)")
        void auth014_bearerUndefinedFallback_success() throws Exception {
            Cookie adminCookie = createAdminAuthCookie();

            mockMvc.perform(get("/api/v1/auth/me")
                            .header("Authorization", "Bearer undefined")
                            .cookie(adminCookie))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.data.workerId").value(ADMIN_WORKER_ID));
        }
    }

    // =========================================================================
    // 4. 세션 종료 및 RBAC 권한 격리 검증 (AUTH-016 ~ AUTH-018)
    // =========================================================================
    @Nested
    @DisplayName("4. 세션 종료 및 RBAC 권한 격리 검증")
    class LifecycleAndRbacTests {

        @Test
        @DisplayName("AUTH-016 & AUTH-017: 로그아웃 시 쿠키 즉시 만료(Max-Age=0) 및 이후 보호 API 접근 차단")
        void auth016_and_017_logout_and_reaccess_blocked() throws Exception {
            Cookie adminAuthCookie = loginAsAdminHttp();
            Cookie xsrfCookie = obtainXsrfCookie();

            // 1. 유효한 로그인 세션에서 로그아웃 호출 -> Set-Cookie Max-Age=0 검증 (AUTH-016)
            mockMvc.perform(post("/api/v1/auth/logout")
                            .cookie(adminAuthCookie, xsrfCookie)
                            .header(CSRF_HEADER_NAME, xsrfCookie.getValue()))
                    .andExpect(status().isOk())
                    .andExpect(cookie().maxAge(ACCESS_TOKEN_COOKIE_NAME, 0));

            // 2. 만료 후(쿠키 없이) 보호된 API 호출 -> 401 차단 확인 (AUTH-017)
            mockMvc.perform(get("/api/v1/inventories"))
                    .andExpect(status().isUnauthorized());
        }

        @Test
        @DisplayName("AUTH-018: 현장 작업자(WORKER)가 관리자 전용 입고 API 접근 시 403 Forbidden 인가 차단")
        void auth018_worker_accessAdminApi_forbidden() throws Exception {
            Cookie workerToken = createWorkerAuthCookie();
            Cookie xsrfCookie = obtainXsrfCookie();

            mockMvc.perform(post("/api/v1/inventories/1/receive")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"quantity\": 10.0, \"referenceNo\": \"TEST-REC\"}")
                            .cookie(workerToken, xsrfCookie)
                            .header(CSRF_HEADER_NAME, xsrfCookie.getValue()))
                    .andExpect(status().isForbidden());
        }
    }
}