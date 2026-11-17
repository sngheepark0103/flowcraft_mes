package com.flowcraft.mes.domain.inventory.service;

import com.flowcraft.mes.domain.inventory.dto.InventoryHistoryResponse;
import com.flowcraft.mes.domain.inventory.dto.InventoryResponse;
import com.flowcraft.mes.domain.inventory.dto.StockIssueRequest;
import com.flowcraft.mes.domain.inventory.dto.StockReceiveRequest;
import com.flowcraft.mes.domain.inventory.entity.Inventory;
import com.flowcraft.mes.domain.inventory.entity.InventoryHistory;
import com.flowcraft.mes.domain.inventory.entity.InventoryTransactionType;
import com.flowcraft.mes.domain.inventory.exception.InventoryNotFoundException;
import com.flowcraft.mes.domain.inventory.repository.InventoryHistoryRepository;
import com.flowcraft.mes.domain.inventory.repository.InventoryRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.UUID;

/**
 * 재고 원장 관리 및 수불 감사 이력 처리를 담당하는 엔터프라이즈 도메인 서비스 구현체.
 */
@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class InventoryServiceImpl implements InventoryService {

    private final InventoryRepository inventoryRepository;
    private final InventoryHistoryRepository inventoryHistoryRepository;
    private Inventory findInventoryById(Long id) {
        return inventoryRepository.findById(id)
                .orElseThrow(() -> new InventoryNotFoundException(id));
    }

    @Override
    public List<InventoryResponse> getAllInventories() {
        return inventoryRepository.findAll().stream()
                .map(InventoryResponse::from)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public InventoryResponse getInventoryById(Long id) {
        Inventory inventory = inventoryRepository.findById(id)
                .orElseThrow(() -> new InventoryNotFoundException(id));
        return InventoryResponse.from(inventory);
    }


    @Override
    @Transactional
    public Inventory issueStock(Long inventoryId, StockIssueRequest request, String workerId) {
        Inventory inventory = findInventoryById(inventoryId);
        BigDecimal beforeQty = inventory.getCurrentQty();

        // 1. 도메인 엔티티 무결성 가드 동작 (가용 재고 부족 시 InsufficientStockException -> 409 Conflict)
        inventory.deductStock(request.getQuantity());
        BigDecimal afterQty = inventory.getCurrentQty();

        // 2. 불변 수불 이력(Audit Trail) 생성
        InventoryHistory history = InventoryHistory.record(
                inventory,
                InventoryTransactionType.ISSUED,
                request.getQuantity(),
                beforeQty,
                afterQty,
                request.getReferenceNo(),
                workerId,
                request.getReason() != null ? request.getReason() : "생산 현장 자재 불출"
        );

        inventoryHistoryRepository.save(history);
        log.info("[재고 출고 완료] inventoryId={}, 출고수량={}, 잔여재고={}, workerId={}",
                inventoryId, request.getQuantity(), afterQty, workerId);

        return inventory;
    }

    @Override
    @Transactional
    public Inventory receiveStock(Long inventoryId, StockReceiveRequest request, String workerId) {
        Inventory inventory = findInventoryById(inventoryId);
        BigDecimal beforeQty = inventory.getCurrentQty();

        // 1. 도메인 수량 증가
        inventory.addStock(request.getQuantity());
        BigDecimal afterQty = inventory.getCurrentQty();

        // 2. 수불 이력 적재
        InventoryHistory history = InventoryHistory.record(
                inventory,
                InventoryTransactionType.INBOUND,
                request.getQuantity(),
                beforeQty,
                afterQty,
                request.getReferenceNo(),
                workerId,
                request.getReason() != null ? request.getReason() : "자재 정상 입고"
        );

        inventoryHistoryRepository.save(history);
        log.info("[재고 입고 완료] inventoryId={}, 입고수량={}, 현재재고={}, workerId={}",
                inventoryId, request.getQuantity(), afterQty, workerId);

        return inventory;
    }

    @Override
    @Transactional
    public Inventory adjustStock(Long inventoryId, BigDecimal targetQty, String workerId, String reason) {
        // [검증] 실사 목표 수량은 0 이상이어야 함 (0은 완전 소진으로 허용, 음수만 엄격 차단)
        if (targetQty == null || targetQty.signum() < 0) {
            throw new IllegalArgumentException("실사 목표 재고 수량은 0 이상이어야 합니다. (입력값: " + targetQty + ")");
        }

        Inventory inventory = findInventoryById(inventoryId);
        BigDecimal beforeQty = inventory.getCurrentQty();
        int compareResult = targetQty.compareTo(beforeQty);

        if (compareResult == 0) {
            log.info("[재고 조정 스킵] 변동 수량 없음. 현재재고={}", beforeQty);
            return inventory;
        }

        InventoryTransactionType transType;
        BigDecimal diffQty;

        if (compareResult > 0) {
            // 실사 결과 장부보다 실물이 많은 경우 -> 증가 조정
            diffQty = targetQty.subtract(beforeQty);
            inventory.addStock(diffQty);
            transType = InventoryTransactionType.ADJUSTMENT_IN;
        } else {
            // 실사 결과 장부보다 실물이 부족한 경우 -> 감소 조정
            diffQty = beforeQty.subtract(targetQty);
            inventory.deductStock(diffQty);
            transType = InventoryTransactionType.ADJUSTMENT_OUT;
        }

        BigDecimal afterQty = inventory.getCurrentQty();

        // 전표 번호 유일성 보장 채번
        String adjustmentDocNo = String.format("ADJ-%s-%s",
                LocalDate.now().format(DateTimeFormatter.BASIC_ISO_DATE),
                UUID.randomUUID().toString().substring(0, 8).toUpperCase());

        // 수불 이력 적재
        InventoryHistory history = InventoryHistory.record(
                inventory,
                transType,
                diffQty,
                beforeQty,
                afterQty,
                adjustmentDocNo,
                workerId,
                reason != null ? reason : "관리자 정기 실사 재고 조정"
        );

        inventoryHistoryRepository.save(history);
        log.info("[재고 실사 조정 완료] inventoryId={}, 전표번호={}, 조정유형={}, 변동수량={}, 최종재고={}, workerId={}",
                inventoryId, adjustmentDocNo, transType, diffQty, afterQty, workerId);

        return inventory;
    }

    @Override
    public Page<InventoryHistoryResponse> getHistories(Long inventoryId, Pageable pageable) {
        findInventoryById(inventoryId); // 원장 존재 여부 사전 검증
        return inventoryHistoryRepository.findByInventoryIdWithDetails(inventoryId, pageable)
                .map(InventoryHistoryResponse::from);
    }
}