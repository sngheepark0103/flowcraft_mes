package com.flowcraft.mes.domain.user.dto;

/**
 * 로그인 성공 시 브라우저에 반환하는 안전한 사용자 프로필 DTO.
 * (XSS 방어를 위해 JWT 토큰은 배제하고 순수 사용자 정보만 전달)
 */
public record LoginSuccessResponse(
        String workerId,
        String name,
        String plantCode,
        String role
) {}
