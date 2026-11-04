package com.flowcraft.mes.global.security.service;

import com.flowcraft.mes.domain.user.dto.LoginRequest;
import com.flowcraft.mes.domain.user.dto.LoginResponse;

/**
 * 사용자 인증 및 토큰 발급 비즈니스 계약을 정의하는 인터페이스.
 */
public interface AuthenticationService {

    /**
     * 사번과 비밀번호를 검증하고, 유효한 경우 JWT Access Token이 포함된 응답 DTO를 발급한다.
     *
     * @param request 로그인 요청 정보 (workerId, password)
     * @return 로그인 사용자 정보 및 서명된 JWT 토큰
     */
    LoginResponse signIn(LoginRequest request);
}
