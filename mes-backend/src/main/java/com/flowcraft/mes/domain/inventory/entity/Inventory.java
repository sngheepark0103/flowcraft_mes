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
 * <p>도메인 설계 원칙 (DDD - Rich Domain Model):</p>
 * <ul>
 *   <li>단순히 데이터를 담는 수동적 구조체가 아닌, 재고 증감 비즈니스 로직({@link #addStock}, {@link #deductStock})을 엔티티 내부에 캡슐화</li>
 *   <li>출하 시 가용 재고 부족에 대한 정합성 검증 규칙을 엔티티가 직접 수행하여 음수 재고 발생을 원천 차단</li>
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
     * @param qty 입고된 수량
     */
    public void addStock(BigDecimal qty) {
        this.currentQty = this.currentQty.add(qty);
    }

    /**
     * 출하 처리에 따른 가용 재고 차감 비즈니스 로직.
     *
     * <p>현재 가용 재고보다 많은 수량 차감 요청 시 {@link IllegalStateException} 예외를 발생시켜
     * 트랜잭션을 즉시 롤백하고 데이터 무결성을 보장한다.</p>
     *
     * @param qty 차감할 출하 요청 수량
     * @throws IllegalStateException 가용 재고(currentQty)가 출하 수량(qty)보다 부족한 경우
     */
    public void deductStock(BigDecimal qty) {
        if (this.currentQty.compareTo(qty) < 0) {
            throw new IllegalStateException("현재 가용 재고(" + this.currentQty + ")보다 많은 수량(" + qty + ")을 출하할 수 없습니다.");
        }
        this.currentQty = this.currentQty.subtract(qty);
    }

    /**
     * 출하 취소 또는 반품 처리에 따른 재고 원상 복구(롤백) 로직.
     *
     * @param qty 복구할 수량
     */
    public void restoreStock(BigDecimal qty) {
        this.currentQty = this.currentQty.add(qty);
    }
}
