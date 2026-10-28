package com.flowcraft.mes.domain.user.entity;

import com.flowcraft.mes.global.common.BaseTimeEntity;
import jakarta.persistence.*;
import lombok.*;

/**
 * MES 시스템 사용자(작업자/관리자) 계정 및 권한 정보를 관리하는 핵심 엔티티.
 *
 * <p>보안 및 무결성 설계 원칙:</p>
 * <ul>
 *   <li><b>테이블 명명 규칙:</b> RDBMS 표준 시스템 예약어(USER)와의 충돌을 방지하기 위해 복수형 {@code users} 테이블로 매핑</li>
 *   <li><b>무결성 보호:</b> {@link AccessLevel#PROTECTED} 기본 생성자를 강제하여 필수 필드가 결여된 불완전한 객체 생성을 원천 차단</li>
 *   <li><b>BOLA(Broken Object Level Authorization) 방어:</b> 멀티 팩토리 환경에서 타 사업장 데이터 침범을 차단하기 위해 소속 사업장 코드({@code plantCode})를 필수 컬럼으로 포함</li>
 *   <li><b>권한 안정성:</b> {@link EnumType#STRING}을 지정하여 Enum 추가/순서 변경에 따른 데이터 변질 및 권한 왜곡 방지</li>
 * </ul>
 */
@Entity
@Table(name = "users")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
@Builder
public class User extends BaseTimeEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // 작업자 사번 (로그인 고유 식별자 ID, UK)
    @Column(name = "worker_id", nullable = false, unique = true, length = 50)
    private String workerId;

    // 단방향 BCrypt 해시 암호화된 비밀번호
    @Column(nullable = false, length = 200)
    private String password;

    // 작업자 이름
    @Column(nullable = false, length = 50)
    private String name;

    // 소속 부서
    @Column(length = 50)
    private String department;

    // 소속 사업장/공장 코드 (예: PLANT-ULSAN, PLANT-CHANGWON - BOLA 인가 격리용)
    @Column(name = "plant_code", nullable = false, length = 50)
    private String plantCode;

    // 시스템 접근 권한 (ROLE_ADMIN, ROLE_MANAGER, ROLE_WORKER)
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Role role;
}
