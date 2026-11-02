package com.flowcraft.mes.domain.inventory.entity;

import com.flowcraft.mes.domain.item.entity.Item;
import com.flowcraft.mes.global.common.BaseTimeEntity;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * 창고별 품목 가용 재고 및 안전 재고를 관리하는 재고 원장(Inventory) 엔티티.
 *
 * <p>도메인 설계 및 동시성 원칙 (DDD - Rich Domain Model):</p>
 * <ul>
 *   <li><b>도메인 무결성 보장:</b> {@code signum() <= 0} 가드 클로즈를 통해 음수/0 수량 조작 공격 및 버그를 원천 차단</li>
 *   <li><b>동시성 충돌 방어(Lost Update):</b> JPA {@link Version} 낙관적 락(Optimistic Lock)을 적용하여 동시 출고 시 재고 덮어쓰기 방지</li>
 *   <li><b>안전 재고 도메인 규칙:</b> 가용 재고가 안전 재고 미만인지 판별하는 도메인 로직({@link #isUnderSafetyStock}) 캡슐화</li>
 * </ul>
 */
@Entity
@Table(name = "tb_inventory", uniqueConstraints = {
        @UniqueConstraint(name = "uk_item_warehouse", columnNames = {"item_id", "warehouse_code"})
})
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Inventory extends BaseTimeEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // 품목 마스터 연관관계 (지연 로딩 LAZY 적용으로 N+1 성능 문제 방지)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "item_id", nullable = false)
    private Item item;

    // 보관 창고 코드 (예: WH-MAIN, WH-LINE-01)
    @Column(name = "warehouse_code", nullable = false, length = 50)
    private String warehouseCode;

    // 현재 실시간 가용 수량
    @Column(name = "current_qty", nullable = false, precision = 12, scale = 2)
    private BigDecimal currentQty;

    // 안전 재고 기준 수량
    @Column(name = "safety_stock", precision = 12, scale = 2)
    private BigDecimal safetyStock;

    // 동시 출고 및 재고 변경 시 갱신 손실(Lost Update)을 방지하기 위한 낙관적 락 버전
    @Version
    private Long version;

    @Builder
    public Inventory(Item item, String warehouseCode, BigDecimal currentQty, BigDecimal safetyStock) {
        this.item = item;
        this.warehouseCode = warehouseCode != null ? warehouseCode : "WH-MAIN";
        this.currentQty = currentQty != null ? currentQty : BigDecimal.ZERO;
        this.safetyStock = safetyStock != null ? safetyStock : BigDecimal.ZERO;
    }

    /**
     * 입고 또는 생산 완료 실적에 따른 가용 재고 증가 로직.
     *
     * @param qty 입고된 수량 (0보다 큰 양수여야 함)
     */
    public void addStock(BigDecimal qty) {
        validateQuantity(qty);
        this.currentQty = this.currentQty.add(qty);
    }

    /**
     * 출하 처리에 따른 가용 재고 차감 비즈니스 로직.
     *
     * @param qty 차감할 출하 요청 수량 (0보다 큰 양수여야 함)
     * @throws IllegalStateException 가용 재고(currentQty)가 출하 수량(qty)보다 부족한 경우
     */
    public void deductStock(BigDecimal qty) {
        validateQuantity(qty);

        if (this.currentQty.compareTo(qty) < 0) {
            throw new IllegalStateException("현재 가용 재고(" + this.currentQty + ")보다 많은 수량(" + qty + ")을 출하할 수 없습니다.");
        }
        this.currentQty = this.currentQty.subtract(qty);
    }

    /**
     * 출하 취소 또는 반품 처리에 따른 재고 원상 복구(롤백) 로직.
     *
     * @param qty 복구할 수량 (0보다 큰 양수여야 함)
     */
    public void restoreStock(BigDecimal qty) {
        validateQuantity(qty);
        this.currentQty = this.currentQty.add(qty);
    }

    /**
     * 현재 재고가 안전 재고 기준선 미만으로 떨어졌는지 여부를 확인한다.
     * (구매팀 보충 발주 알림 트리거 등에 활용)
     *
     * @return 안전 재고 미만인 경우 true
     */
    public boolean isUnderSafetyStock() {
        if (this.safetyStock == null || this.safetyStock.signum() <= 0) {
            return false;
        }
        return this.currentQty.compareTo(this.safetyStock) < 0;
    }

    /**
     * 재고 증감 수량이 유효한 양수인지 검증하는 내부 도메인 가드(Guard).
     */
    private void validateQuantity(BigDecimal qty) {
        if (qty == null || qty.signum() <= 0) {
            throw new IllegalArgumentException("재고 변동 수량은 0보다 큰 양수여야 합니다. (입력값: " + qty + ")");
        }
    }
}
