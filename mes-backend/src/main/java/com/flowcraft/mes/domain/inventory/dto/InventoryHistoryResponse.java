package com.flowcraft.mes.domain.inventory.dto;

import com.flowcraft.mes.domain.inventory.entity.InventoryHistory;
import com.flowcraft.mes.domain.inventory.entity.InventoryTransactionType;
import lombok.Builder;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 재고 수불 이력 조회 전용 응답 DTO.
 * <p>엔티티 직접 노출에 따른 지연 로딩 예외 및 순환 참조를 원천 차단한다.</p>
 */
@Getter
@Builder
public class InventoryHistoryResponse {

    private Long id;
    private Long inventoryId;
    private String itemCode;
    private String itemName;
    private String warehouseCode;
    private InventoryTransactionType transactionType;
    private String transactionTypeName;
    private BigDecimal changeQty;
    private BigDecimal beforeQty;
    private BigDecimal afterQty;
    private String referenceNo;
    private String workerId;
    private String reason;
    private LocalDateTime createdAt;

    public static InventoryHistoryResponse from(InventoryHistory history) {
        return InventoryHistoryResponse.builder()
                .id(history.getId())
                .inventoryId(history.getInventory().getId())
                .itemCode(history.getInventory().getItem().getItemCode())
                .itemName(history.getInventory().getItem().getItemName())
                .warehouseCode(history.getInventory().getWarehouseCode())
                .transactionType(history.getTransactionType())
                .transactionTypeName(history.getTransactionType().getDescription())
                .changeQty(history.getChangeQty())
                .beforeQty(history.getBeforeQty())
                .afterQty(history.getAfterQty())
                .referenceNo(history.getReferenceNo())
                .workerId(history.getWorkerId())
                .reason(history.getReason())
                .createdAt(history.getCreatedAt())
                .build();
    }
}