package com.flowcraft.mes.global.common;

import jakarta.persistence.Column;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.MappedSuperclass;
import lombok.Getter;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;

/**
 * 전사 도메인 엔티티의 생성 일시 및 수정 일시를 자동 추적하는 공통 감사(Audit) 매핑 슈퍼클래스.
 *
 * <p>보안 및 무결성 설계 원칙:</p>
 * <ul>
 *   <li><b>JPA Auditing 적용:</b> {@link AuditingEntityListener}를 통해 엔티티의 INSERT 및 UPDATE 시점을 자동으로 기록하여 데이터 변경 추적성 확보</li>
 *   <li><b>매핑 상속:</b> {@link MappedSuperclass}를 선언하여 독립 테이블 생성 없이 하위 엔티티에 감사 컬럼 매핑 정보 상속</li>
 *   <li><b>단독 인스턴스화 차단:</b> 추상 클래스({@code abstract})로 정의하여 불완전한 단독 객체 생성을 원천 차단</li>
 *   <li><b>이력 불변성 보장:</b> 생성 일시({@code createdAt})의 {@code updatable = false} 제약으로 최초 등록 시점의 영구 불변성 보장</li>
 * </ul>
 */
@Getter
@MappedSuperclass
@EntityListeners(AuditingEntityListener.class)
public abstract class BaseTimeEntity {

    // 데이터 최초 등록 일시 (수정 불가 제약 적용)
    @CreatedDate
    @Column(name = "created_at", updatable = false, nullable = false)
    private LocalDateTime createdAt;

    // 데이터 최종 변경 일시
    @LastModifiedDate
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
}
