package com.flowcraft.mes.domain.pop.entity;

import com.flowcraft.mes.global.common.BaseTimeEntity;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * [학습 포인트 - WorkExecution 엔티티]
 * 현장단말기(POP)에서 작업자가 착공, 일시정지, 종료를 누를 때마다 기록되는 실시간 공정 실적 엔티티입니다.
 * 
 * 면접 핵심 포인트:
 * - 상태 전이(State Transition): READY -> RUNNING -> PAUSED -> DONE 흐름을 
 *   외부에서 필드를 직접 바꾸지 못하게 하고, 도메인 비즈니스 메서드(start, pause, complete)를 통해 안전하게 캡슐화했습니다.
 */
@Entity
@Table(name = "tb_work_execution", indexes = {
    @Index(name = "idx_work_execution_status", columnList = "status, start_at")
})
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class WorkExecution extends BaseTimeEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "work_order_no", nullable = false, length = 50)
    private String workOrderNo;

    @Column(name = "worker_id", nullable = false, length = 50)
    private String workerId; // 작업자 사번

    @Column(name = "worker_name", nullable = false, length = 50)
    private String workerName;

    @Column(name = "machine_code", nullable = false, length = 50)
    private String machineCode; // 투입 설비 코드

    @Column(name = "start_at")
    private LocalDateTime startAt;

    @Column(name = "end_at")
    private LocalDateTime endAt;

    @Column(name = "good_qty", precision = 12, scale = 2)
    private BigDecimal goodQty;

    @Column(name = "defect_qty", precision = 12, scale = 2)
    private BigDecimal defectQty;

    @Column(name = "defect_reason", length = 100)
    private String defectReason;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private ExecutionStatus status;

    @Builder
    public WorkExecution(String workOrderNo, String workerId, String workerName, String machineCode) {
        this.workOrderNo = workOrderNo;
        this.workerId = workerId;
        this.workerName = workerName;
        this.machineCode = machineCode;
        this.goodQty = BigDecimal.ZERO;
        this.defectQty = BigDecimal.ZERO;
        this.status = ExecutionStatus.READY;
    }

    // 착공 메서드
    public void start() {
        this.status = ExecutionStatus.RUNNING;
        this.startAt = LocalDateTime.now();
    }

    // 일시정지 메서드
    public void pause() {
        this.status = ExecutionStatus.PAUSED;
    }

    // 재개 메서드
    public void resume() {
        this.status = ExecutionStatus.RUNNING;
    }

    // 완료 메서드
    public void complete(BigDecimal goodQty, BigDecimal defectQty, String defectReason) {
        this.status = ExecutionStatus.DONE;
        this.endAt = LocalDateTime.now();
        this.goodQty = goodQty;
        this.defectQty = defectQty != null ? defectQty : BigDecimal.ZERO;
        this.defectReason = defectReason;
    }
}
