package com.flowcraft.mes.domain.user.entity;
// 프론트엔드의 Role.js와 1:1로 매칭되는 권한 열거형

/*
Spring Security의 기본 규칙은 hasRole("ADMIN")은 내부적으로 앞에 ROLE_ 이라는 접두사를 자동으로 붙여서 검사한다.
그래서 권한 이름은 관례적으로 ROLE_로 시작하게 만든다.
 */
public enum Role {
    ROLE_ADMIN, // 시스템 총괄 관리자
    ROLE_MANAGER, // 생산,품질 관리 책임자
    ROLE_WORKER // 현장 작업자(POP 터미널)
}
