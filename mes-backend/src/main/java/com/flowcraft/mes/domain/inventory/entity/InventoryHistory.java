package com.flowcraft.mes.domain.inventory.entity;

import com.flowcraft.mes.domain.inventory.exception.InvalidStockQuantityException;
import com.flowcraft.mes.global.common.BaseTimeEntity;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * 재고 변동 내역을 영구 보존하는 수불 이력(Audit Trail) 엔티티.
 *
 * <p>회계 및 감사 원칙:</p>
 * <ul>
 *   <li>INSERT만 허용되며 UPDATE 및 DELETE는 엄격히 금지된다.</li>
 *   <li>도메인 무결성을 위해 정적 팩토리 메서드({@link #record})를 통해서만 생성된다.</li>
 * </ul>
 */
@Entity
@Table(name = "tb_inventory_history", indexes = {
        @Index(name = "idx_history_inventory", columnList = "inventory_id"),
        @Index(name = "idx_history_ref_no", columnList = "reference_no")
})
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class InventoryHistory extends BaseTimeEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // 어떤 재고 품목/창고의 변동인지 참조 (불필요한 즉시 로딩 방지를 위해 LAZY 적용)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "inventory_id", nullable = false)
    private Inventory inventory;

    // 수불 변동 유형 (INBOUND, ISSUED, CONSUMED, ADJUSTMENT_IN 등)
    @Enumerated(EnumType.STRING)
    @Column(name = "transaction_type", nullable = false, length = 30)
    private InventoryTransactionType transactionType;

    // 변동 수량 (항상 0보다 큰 양수로 기록)
    @Column(name = "change_qty", nullable = false, precision = 12, scale = 2)
    private BigDecimal changeQty;

    // 변동 직전 재고 잔고 스냅샷
    @Column(name = "before_qty", nullable = false, precision = 12, scale = 2)
    private BigDecimal beforeQty;

    // 변동 직후 재고 잔고 스냅샷
    @Column(name = "after_qty", nullable = false, precision = 12, scale = 2)
    private BigDecimal afterQty;

    // 연관 작업지시번호 / 출하번호 / 구매발주번호 (역추적용 참조 키)
    @Column(name = "reference_no", length = 100)
    private String referenceNo;

    // 처리 작업자 또는 관리자 사번
    @Column(name = "worker_id", nullable = false, length = 50)
    private String workerId;

    // 변동 사유 및 상세 비고
    @Column(name = "reason", length = 255)
    private String reason;

    // 외부에서 무분별한 new 호출 차단 (private 생성자)
    private InventoryHistory(Inventory inventory,
                             InventoryTransactionType transactionType,
                             BigDecimal changeQty,
                             BigDecimal beforeQty,
                             BigDecimal afterQty,
                             String referenceNo,
                             String workerId,
                             String reason) {
        this.inventory = inventory;
        this.transactionType = transactionType;
        this.changeQty = changeQty;
        this.beforeQty = beforeQty;
        this.afterQty = afterQty;
        this.referenceNo = referenceNo;
        this.workerId = workerId;
        this.reason = reason;
    }

    /**
     * 재고 수불 이력을 생성하는 유일한 도메인 정적 팩토리 메서드.
     * <p>필수 감사 정보 및 수량의 무결성을 철저히 검증한 후 불변 객체를 반환한다.</p>
     */
    public static InventoryHistory record(Inventory inventory,
                                          InventoryTransactionType type,
                                          BigDecimal changeQty,
                                          BigDecimal beforeQty,
                                          BigDecimal afterQty,
                                          String referenceNo,
                                          String workerId,
                                          String reason) {
        if (inventory == null) {
            throw new IllegalArgumentException("수불 이력 기록을 위한 재고 원장(Inventory) 정보는 필수입니다.");
        }
        if (type == null) {
            throw new IllegalArgumentException("재고 변동 유형(InventoryTransactionType)은 필수입니다.");
        }
        if (changeQty == null || changeQty.signum() <= 0) {
            throw new InvalidStockQuantityException(changeQty);
        }
        if (beforeQty == null || afterQty == null) {
            throw new IllegalArgumentException("변동 전/후 재고 잔고 스냅샷은 필수입니다.");
        }
        if (workerId == null || workerId.isBlank()) {
            throw new IllegalArgumentException("수불 처리를 수행한 작업자 사번(workerId)은 필수입니다.");
        }

        return new InventoryHistory(
                inventory,
                type,
                changeQty,
                beforeQty,
                afterQty,
                referenceNo,
                workerId,
                reason
        );
    }
}