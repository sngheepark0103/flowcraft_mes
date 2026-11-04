package com.flowcraft.mes.domain.user.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 로그인 성공 시 반환되는 고도화된 작업자 인증 응답 DTO.
 */
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LoginResponse {

    private String token;        // JWT Access Token 문자열
    private String tokenType;    // "Bearer"
    private long expiresIn;      // 토큰 만료 시간 (초 단위 - 쿠키 maxAge 및 프론트 타이머 동기화용)
    private String workerId;     // 작업자 사번
    private String name;         // 작업자 이름
    private String department;   // 소속 부서
    private String plantCode;    // 소속 사업장 코드 (BOLA 방어용)
    private String role;         // 대표 권한
    private List<String> roles;  // 보유 전체 권한 목록
}
