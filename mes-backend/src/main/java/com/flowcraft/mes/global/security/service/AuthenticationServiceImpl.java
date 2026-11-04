package com.flowcraft.mes.global.security.service;

import com.flowcraft.mes.domain.user.dto.LoginRequest;
import com.flowcraft.mes.domain.user.dto.LoginResponse;
import com.flowcraft.mes.global.security.UserPrincipal;
import com.flowcraft.mes.global.security.jwt.JwtProvider;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.*;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.stream.Collectors;

/**
 * {@link AuthenticationService} 인터페이스의 고도화된 엔터프라이즈 구현체.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AuthenticationServiceImpl implements AuthenticationService {

    private final AuthenticationManager authenticationManager;
    private final JwtProvider jwtProvider;

    @Override
    @Transactional(readOnly = true)
    public LoginResponse signIn(LoginRequest request) {
        // 1. 스프링 시큐리티 인증 매니저 자격 증명 검증 (사번, 비밀번호)
        Authentication authentication = authenticateUser(request);

        UserPrincipal principal = (UserPrincipal) authentication.getPrincipal();

        // 2. [BOLA 방어] 공장 코드(plantCode) 무결성 검증
        if (!StringUtils.hasText(principal.getPlantCode())) {
            log.error("보안 경고 - 소속 공장 코드가 없는 사용자 접근 시도: {}", principal.getWorkerId());
            throw new BadCredentialsException("소속 사업장 정보가 유효하지 않아 로그인할 수 없습니다.");
        }

        // 3. [권한 추출 안전장치] 다중 권한 수집 및 NoSuchElementException 원천 방어
        List<String> roles = principal.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .collect(Collectors.toList());

        String primaryRole = roles.isEmpty() ? "ROLE_WORKER" : roles.get(0);

        // 4. JWT Access Token 발급 (사번, 권한, 공장코드 탑재)
        String token = jwtProvider.generateToken(principal.getWorkerId(), primaryRole, principal.getPlantCode());

        // 5. 보안 감사(Audit) 로깅
        log.info("인증 성공 - 사번: {}, 이름: {}, 공장: {}, 권한: {}",
                principal.getWorkerId(), principal.getName(), principal.getPlantCode(), roles);

        // 6. [JWT-쿠키 만료 동기화] expiresIn(초 단위) 계산하여 불변 DTO 반환
        return LoginResponse.builder()
                .token(token)
                .tokenType("Bearer")
                .workerId(principal.getWorkerId())
                .name(principal.getName())
                .plantCode(principal.getPlantCode())
                .expiresIn(jwtProvider.getExpirationSeconds())
                // JwtProvider 단일 출처에서 조회 (JWT exp와 동기화)
                .role(primaryRole)
                .roles(roles)
                .build();
    }

    private Authentication authenticateUser(LoginRequest request) {
        try {
            return authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(request.getWorkerId(), request.getPassword())
            );
        } catch (BadCredentialsException e) {
            log.warn("인증 실패 - 비밀번호 불일치 (사번: {})", request.getWorkerId());
            throw e;
        } catch (LockedException e) {
            log.warn("인증 실패 - 잠긴 계정 (사번: {})", request.getWorkerId());
            throw e;
        } catch (DisabledException e) {
            log.warn("인증 실패 - 비활성 계정 (사번: {})", request.getWorkerId());
            throw e;
        } catch (AccountExpiredException | CredentialsExpiredException e) {
            log.warn("인증 실패 - 만료된 계정/비밀번호 (사번: {})", request.getWorkerId());
            throw e;
        }
    }
}
