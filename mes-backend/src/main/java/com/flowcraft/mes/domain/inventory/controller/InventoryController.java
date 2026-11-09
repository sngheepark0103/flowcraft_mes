package com.flowcraft.mes.domain.inventory.controller;

import com.flowcraft.mes.domain.inventory.entity.Inventory;
import com.flowcraft.mes.domain.inventory.repository.InventoryRepository;
import com.flowcraft.mes.global.common.ApiResponse;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/v1/inventories")
@RequiredArgsConstructor
public class InventoryController {

    private final InventoryRepository inventoryRepository;

    /**
     * 전체 재고 목록 조회 (로그인한 모든 작업자/관리자 접근 가능)
     */
    @GetMapping
    public ApiResponse<List<Inventory>> getInventories() {
        return ApiResponse.success(inventoryRepository.findAll());
    }

    /**
     * 관리자 전용 재고 입고/실사 조정 API (ROLE_ADMIN만 호출 가능, ROLE_WORKER 호출 시 403 차단)
     */
    @PostMapping("/{id}/add")
    @PreAuthorize("hasRole('ADMIN')")
    @Transactional
    public ApiResponse<Inventory> addStock(
            @PathVariable Long id,
            @RequestBody StockAdjustRequest request) {
        Inventory inventory = inventoryRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("존재하지 않는 재고 ID입니다: " + id));

        inventory.addStock(request.getQuantity());
        return ApiResponse.success("재고 수량이 정상적으로 추가되었습니다.", inventory);
    }

    @Getter
    @NoArgsConstructor
    public static class StockAdjustRequest {
        private BigDecimal quantity;
    }
}