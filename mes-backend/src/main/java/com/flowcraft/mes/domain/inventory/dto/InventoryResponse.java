package com.flowcraft.mes.domain.inventory.dto;

import com.flowcraft.mes.domain.inventory.entity.Inventory;
import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 가용 재고 및 안전 재고 상태를 클라이언트에 전달하는 불변 응답 DTO.
 */
@Getter
@Builder
public class InventoryResponse {

    private Long inventoryId;
    private Long itemId;
    private String itemCode;
    private String itemName;
    private String warehouseCode;
    private BigDecimal currentQty;
    private BigDecimal safetyStockQty;
    private boolean isUnderSafetyStock;
    private LocalDateTime updatedAt;

    public static InventoryResponse from(Inventory inventory) {
        if (inventory == null) {
            return null;
        }

        String itemCode = null;
        String itemName = null;
        Long itemId = null;

        if (inventory.getItem() != null) {
            itemId = inventory.getItem().getId();
            itemCode = inventory.getItem().getItemCode();
            itemName = inventory.getItem().getItemName();
        }

        return InventoryResponse.builder()
                .inventoryId(inventory.getId())
                .itemId(itemId)
                .itemCode(itemCode)
                .itemName(itemName)
                .warehouseCode(inventory.getWarehouseCode())
                .currentQty(inventory.getCurrentQty())
                .safetyStockQty(inventory.getSafetyStock())
                .isUnderSafetyStock(inventory.isUnderSafetyStock())
                .updatedAt(inventory.getUpdatedAt())
                .build();
    }
}