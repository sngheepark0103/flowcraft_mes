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
 * [학습 포인트 - Inventory 재고 원장]
 * 실시간 창고별 가용 재고를 관리하는 핵심 엔티티입니다.
 * 
 * 면접 핵심 포인트:
 * - 재고 차감 비즈니스 로직(deductStock)을 엔티티 내부에 캡슐화했습니다.
 * - 가용 재고보다 많은 수량을 출하하려 할 때 즉시 예외(IllegalStateException)를 발생시켜 
 *   트랜잭션 롤백을 유도하고 데이터 무결성을 보장합니다.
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

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "item_id", nullable = false)
    private Item item;

    @Column(name = "warehouse_code", nullable = false, length = 50)
    private String warehouseCode;

    @Column(name = "current_qty", nullable = false, precision = 12, scale = 2)
    private BigDecimal currentQty;

    @Column(name = "safety_stock", precision = 12, scale = 2)
    private BigDecimal safetyStock;

    @Builder
    public Inventory(Item item, String warehouseCode, BigDecimal currentQty, BigDecimal safetyStock) {
        this.item = item;
        this.warehouseCode = warehouseCode != null ? warehouseCode : "WH-MAIN";
        this.currentQty = currentQty != null ? currentQty : BigDecimal.ZERO;
        this.safetyStock = safetyStock != null ? safetyStock : BigDecimal.ZERO;
    }

    // 입고 처리
    public void addStock(BigDecimal qty) {
        this.currentQty = this.currentQty.add(qty);
    }

    // 출하 시 재고 차감 (비즈니스 무결성 검증)
    public void deductStock(BigDecimal qty) {
        if (this.currentQty.compareTo(qty) < 0) {
            throw new IllegalStateException("현재 가용 재고(" + this.currentQty + ")보다 많은 수량(" + qty + ")을 출하할 수 없습니다.");
        }
        this.currentQty = this.currentQty.subtract(qty);
    }

    // 출하 취소 시 재고 원상복구(롤백)
    public void restoreStock(BigDecimal qty) {
        this.currentQty = this.currentQty.add(qty);
    }
}
