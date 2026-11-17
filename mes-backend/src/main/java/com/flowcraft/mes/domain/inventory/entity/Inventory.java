package com.flowcraft.mes.domain.inventory.entity;

import com.flowcraft.mes.domain.inventory.exception.InsufficientStockException;
import com.flowcraft.mes.domain.inventory.exception.InvalidStockQuantityException;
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
 *   <li><b>도메인 무결성 보장:</b> 생성 및 변경 시점에 유효하지 않은 수량을 엔티티 수준에서 차단하여 음수 재고 발생 방지</li>
 *   <li><b>동시성 충돌 방어(Lost Update):</b> JPA {@link Version} 낙관적 락(Optimistic Lock)을 적용하여 동시 출고 시 갱신 손실 방지</li>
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

    // 품목 마스터 연관관계 (불필요한 즉시 로딩을 방지하기 위해 LAZY 적용. 목록 조회 시 Item 정보가 필요하면 fetch join 사용)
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
        if (item == null) {
            throw new IllegalArgumentException("재고 품목(Item)은 필수입니다.");
        }
        if (warehouseCode == null || warehouseCode.isBlank()) {
            throw new IllegalArgumentException("창고 코드는 필수입니다. (누락 시 잘못된 창고 할당 방지)");
        }

        BigDecimal initialQty = currentQty != null ? currentQty : BigDecimal.ZERO;
        BigDecimal initialSafetyStock = safetyStock != null ? safetyStock : BigDecimal.ZERO;

        if (initialQty.signum() < 0) {
            throw new InvalidStockQuantityException(initialQty);
        }
        if (initialSafetyStock.signum() < 0) {
            throw new InvalidStockQuantityException(initialSafetyStock);
        }

        this.item = item;
        this.warehouseCode = warehouseCode;
        this.currentQty = initialQty;
        this.safetyStock = initialSafetyStock;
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
     * @throws InsufficientStockException 가용 재고(currentQty)가 출하 수량(qty)보다 부족한 경우
     */
    public void deductStock(BigDecimal qty) {
        validateQuantity(qty);

        if (this.currentQty.compareTo(qty) < 0) {
            throw new InsufficientStockException(this.currentQty, qty);
        }
        this.currentQty = this.currentQty.subtract(qty);
    }

    /**
     * 출고 취소 또는 반품 처리에 따른 재고 원상 복구(롤백) 로직.
     *
     * @param qty 복구할 수량 (0보다 큰 양수여야 함)
     */
    public void restoreStock(BigDecimal qty) {
        validateQuantity(qty);
        this.currentQty = this.currentQty.add(qty);
    }

    /**
     * 현재 재고가 안전 재고 기준선 미만인지 여부를 확인한다.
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
            throw new InvalidStockQuantityException(qty);
        }
    }
}