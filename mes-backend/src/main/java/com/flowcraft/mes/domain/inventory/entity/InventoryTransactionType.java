package com.flowcraft.mes.domain.inventory.entity;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * 재고 수불 및 감사 추적을 위한 내부 변동 유형 코드.
 */
@Getter
@RequiredArgsConstructor
public enum InventoryTransactionType {

    INBOUND("구매/외주 입고"),
    ISSUED("생산현장 자재 불출"),
    CONSUMED("생산실적에 따른 원자재 소비"),
    PRODUCED("생산완료에 따른 완제품 입고"),
    SHIPPED("완제품 고객 출하"),
    RETURNED("출고 취소/반품에 따른 재고 복구"),
    ADJUSTMENT_IN("실사 조정 증가"),
    ADJUSTMENT_OUT("실사 조정 감소");

    private final String description;
}