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
 * [학습 포인트 - BaseTimeEntity]
 * 모든 테이블에 공통으로 필요한 생성일시(createdAt)와 수정일시(updatedAt)를 
 * 매번 컬럼으로 정의하지 않고, 상속받아 자동으로 관리해주는 공통 감사(Audit) 클래스입니다.
 * 
 * 면접 어필: JPA Auditing을 활용하여 데이터의 생성/수정 시점을 엔티티 단에서 일관되게 보장했습니다.
 */
@Getter
@MappedSuperclass
@EntityListeners(AuditingEntityListener.class)
public abstract class BaseTimeEntity {

    @CreatedDate
    @Column(name = "created_at", updatable = false, nullable = false)
    private LocalDateTime createdAt;

    @LastModifiedDate
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
}
