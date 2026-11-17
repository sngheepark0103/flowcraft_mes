package com.flowcraft.mes.domain.inventory.service;

import com.flowcraft.mes.domain.inventory.dto.InventoryHistoryResponse;
import com.flowcraft.mes.domain.inventory.dto.InventoryResponse;
import com.flowcraft.mes.domain.inventory.dto.StockIssueRequest;
import com.flowcraft.mes.domain.inventory.dto.StockReceiveRequest;
import com.flowcraft.mes.domain.inventory.entity.Inventory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.util.List;

/**
 * 재고 원장 및 수불 트랜잭션 비즈니스 서비스 인터페이스.
 */
public interface InventoryService {

    List<InventoryResponse> getAllInventories();
    InventoryResponse getInventoryById(Long id);

    // 자재 불출 / 출고 처리 (원자적 트랜잭션)
    Inventory issueStock(Long inventoryId, StockIssueRequest request, String workerId);

    // 자재 / 완제품 입고 처리 (원자적 트랜잭션)
    Inventory receiveStock(Long inventoryId, StockReceiveRequest request, String workerId);

    // 관리자 전용 실사 재고 강제 조정 (목표 수량 0 허용, 음수 차단)
    Inventory adjustStock(Long inventoryId, BigDecimal targetQty, String workerId, String reason);

    // 특정 재고의 수불 이력 페이징 조회 (DTO 반환으로 지연로딩 예외 방어)
    Page<InventoryHistoryResponse> getHistories(Long inventoryId, Pageable pageable);



}