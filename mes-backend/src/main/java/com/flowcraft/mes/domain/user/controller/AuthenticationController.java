package com.flowcraft.mes.domain.user.controller;

import com.flowcraft.mes.domain.user.dto.LoginRequest;
import com.flowcraft.mes.domain.user.dto.LoginResponse;
import com.flowcraft.mes.domain.user.dto.LoginSuccessResponse;
import com.flowcraft.mes.global.common.ApiResponse;
import com.flowcraft.mes.global.security.UserPrincipal;
import com.flowcraft.mes.global.security.service.AuthenticationService;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.time.Duration;

/**
 * 사용자 인증 HTTP 요청을 접수하고 HttpOnly 보안 쿠키를 발급하는 프레젠테이션 컨트롤러.
 *
 * <p>대기업 보안 아키텍처 원칙:</p>
 * <ul>
 *   <li><b>순수 HttpOnly 쿠키 인증:</b> 응답 JSON에서 토큰을 배제({@link LoginSuccessResponse})하여 XSS 토큰 탈취 원천 차단</li>
 *   <li><b>Nginx 리버스 프록시 대응:</b> {@code jwt.cookie.secure} 설정 분리를 통해 프록시 뒤의 컨테이너 환경에서도 안전한 쿠키 보장</li>
 *   <li><b>예외 처리 중앙화:</b> 컨트롤러의 try-catch를 배제하고 {@code GlobalExceptionHandler}로 일괄 위임</li>
 * </ul>
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthenticationController {

    private final AuthenticationService authenticationService;

    // 로컬(dev) 환경은 false, 운영(prod Nginx HTTPS) 환경은 true로 설정 주입
    @Value("${jwt.cookie.secure:false}")
    private boolean isSecureCookie;

    // AuthenticationController.java의 signIn 메서드
    @PostMapping("/login")
    public ResponseEntity<ApiResponse<LoginSuccessResponse>> signIn(
            @Valid @RequestBody LoginRequest request) {
        // 1. 서비스에 로그인 및 JWT 발급 위임
        LoginResponse result = authenticationService.signIn(request);
        // 2. JWT를 브라우저 XSS 방어용 HttpOnly + SameSite=Lax 쿠키로 생성
        ResponseCookie cookie = ResponseCookie.from("access_token", result.getToken())
                .httpOnly(true)                                         // 자바스크립트 접근 차단 (XSS 방어)
                .secure(isSecureCookie)                                 // 로컬 false, 운영 true
                .sameSite("Lax")                                        // CSRF 방어
                .path("/")
                .maxAge(Duration.ofSeconds(result.getExpiresIn()))      // 만료 시간 100% 동기화
                .build();
        // 3. JSON 응답에는 순수 사용자 프로필만 전달 (토큰 배제)
        LoginSuccessResponse data = new LoginSuccessResponse(
                result.getWorkerId(),
                result.getName(),
                result.getPlantCode(),
                result.getRole()
        );
        // 4. ResponseEntity 빌더를 통해 쿠키 헤더와 바디를 한 번에 반환
        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, cookie.toString())
                .body(ApiResponse.success("로그인에 성공하였습니다.", data));
    }

    @PostMapping("/logout")
    public ResponseEntity<ApiResponse<Void>> signOut() {
        // 1. 기존 access_token 쿠키를 즉시 만료(Max-Age=0)시키는 빈 쿠키 생성
        // 주의: 생성할 때와 동일한 path("/"), httpOnly, secure, sameSite 속성을 맞춰주어야 브라우저가 정확히 덮어쓰고 삭제함
        ResponseCookie deleteCookie = ResponseCookie.from("access_token", "")
                .httpOnly(true)
                .secure(isSecureCookie)
                .sameSite("Lax")
                .path("/")
                .maxAge(0) // 수명을 0초로 설정하여 즉시 삭제 지시
                .build();
        // 2. Set-Cookie 헤더에 만료 쿠키를 담아 응답 반환
        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, deleteCookie.toString())
                .body(ApiResponse.success("로그아웃에 성공하였습니다.", null));
    }

    /**
     * 현재 세션 사용자 정보 복원 (GET /api/v1/auth/me)
     * - 새로고침 시 브라우저의 HttpOnly JWT 쿠키를 검증하여 세션을 복구합니다.
     * - 쿠키가 없거나 만료되었을 경우 JwtAuthenticationFilter에 의해 401 Unauthorized가 반환됩니다.
     */
    @GetMapping("/me")
    public ResponseEntity<ApiResponse<LoginSuccessResponse>> getMe(
            @AuthenticationPrincipal UserPrincipal principal) {

        LoginSuccessResponse profile = new LoginSuccessResponse(
                principal.getWorkerId(),
                principal.getName(),
                principal.getPlantCode(),
                principal.getRole()
        );
        return ResponseEntity.ok(ApiResponse.success("인증 세션이 유효합니다.", profile));
    }

}
