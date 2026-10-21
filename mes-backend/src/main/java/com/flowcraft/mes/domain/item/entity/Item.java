package com.flowcraft.mes.domain.item.entity;

import com.flowcraft.mes.global.common.BaseTimeEntity;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * [학습 포인트 - Item 엔티티]
 * 기존 sky_mes의 tb_product와 tb_material을 하나로 정규화한 통합 품목 마스터입니다.
 * 
 * 면접 포인트:
 * - @NoArgsConstructor(access = AccessLevel.PROTECTED): JPA 기본 생성자의 접근제한을 protected로 두어 외부에서 무분별한 빈 객체 생성을 차단했습니다.
 * - 무분별한 @Setter 대신 @Builder와 도메인 메서드를 사용하여 객체의 불변성을 유지했습니다.
 */
@Entity
@Table(name = "tb_item", indexes = {
    @Index(name = "idx_item_type", columnList = "item_type")
})
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Item extends BaseTimeEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "item_code", nullable = false, unique = true, length = 50)
    private String itemCode;

    @Column(name = "item_name", nullable = false, length = 150)
    private String itemName;

    @Enumerated(EnumType.STRING)
    @Column(name = "item_type", nullable = false, length = 30)
    private ItemType itemType;

    @Column(name = "spec", length = 255)
    private String spec;

    @Column(name = "unit", nullable = false, length = 20)
    private String unit;

    @Column(name = "safety_stock", precision = 12, scale = 2)
    private BigDecimal safetyStock;

    @Column(name = "unit_cost", precision = 15, scale = 2)
    private BigDecimal unitCost;

    @Column(name = "remark", length = 500)
    private String remark;

    @Builder
    public Item(String itemCode, String itemName, ItemType itemType, String spec, 
                String unit, BigDecimal safetyStock, BigDecimal unitCost, String remark) {
        this.itemCode = itemCode;
        this.itemName = itemName;
        this.itemType = itemType;
        this.spec = spec;
        this.unit = unit != null ? unit : "EA";
        this.safetyStock = safetyStock != null ? safetyStock : BigDecimal.ZERO;
        this.unitCost = unitCost != null ? unitCost : BigDecimal.ZERO;
        this.remark = remark;
    }

    // 비즈니스 수정 메서드
    public void updateInfo(String itemName, String spec, BigDecimal unitCost) {
        this.itemName = itemName;
        this.spec = spec;
        this.unitCost = unitCost;
    }
}
