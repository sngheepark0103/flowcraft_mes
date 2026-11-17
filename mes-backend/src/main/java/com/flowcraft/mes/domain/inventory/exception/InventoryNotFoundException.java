package com.flowcraft.mes.domain.inventory.exception;

import lombok.Getter;

/**
 * 요청한 재고 원장(Inventory) 엔티티가 존재하지 않을 때 발생하는 도메인 예외 (HTTP 404 Not Found 매핑)
 */
@Getter
public class InventoryNotFoundException extends RuntimeException {

    public InventoryNotFoundException(Long inventoryId) {
        super(String.format("존재하지 않는 재고 ID 입니다: %d", inventoryId));
    }

    public InventoryNotFoundException(String message) {
        super(message);
    }
}
