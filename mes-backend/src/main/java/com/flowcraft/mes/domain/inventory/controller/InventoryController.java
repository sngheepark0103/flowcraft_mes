package com.flowcraft.mes.domain.inventory.controller;

import com.flowcraft.mes.domain.inventory.dto.*;
import com.flowcraft.mes.domain.inventory.entity.Inventory;
import com.flowcraft.mes.domain.inventory.service.InventoryService;
import com.flowcraft.mes.global.common.ApiResponse;
import com.flowcraft.mes.global.security.UserPrincipal;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 공장 실시간 재고 원장(Inventory Ledger) 및 수불 감사 트랜잭션을 총괄하는 REST API 컨트롤러.
 *
 * <p>엔터프라이즈 아키텍처 및 거버넌스 원칙 (Enterprise Architecture Governance):</p>
 * <ul>
 *   <li><b>계층 분리 원칙 (Layered Architecture):</b> 컨트롤러는 영속성 계층(Repository)을 직접 참조하지 않으며,
 *       모든 비즈니스 로직과 트랜잭션 오케스트레이션은 {@link InventoryService}에 전담 위임한다.</li>
 *   <li><b>데이터 은닉 및 안정성 (DTO Encapsulation):</b> 내부 JPA Entity를 HTTP 응답으로 직접 노출하지 않고
 *       불변 응답 DTO({@link InventoryResponse}, {@link InventoryHistoryResponse})로 변환하여
 *       직렬화 중 발생할 수 있는 지연 로딩 예외(LazyInitializationException)와 N+1 쿼리 폭탄을 원천 차단한다.</li>
 *   <li><b>신규/기존 적재 분기:</b> 자재 입고(Receive)는 신규 품목 창고 적재(INSERT)와 기존 가용 재고 누적(UPDATE)을
 *       모두 지원하도록 컬렉션 레벨 엔드포인트({@code POST /receive})로 설계한다.</li>
 *   <li><b>DoS 방어 페이지네이션:</b> 수불 이력 조회 시 악의적인 대량 조회 공격을 방지하기 위해 1회 최대 조회 건수를 100건으로 강제 제한한다.</li>
 *   <li><b>감사 추적성 (Traceability):</b> 수불 트랜잭션 시 인증 주체로부터 작업자 사번(Worker ID)을 추출하여 변경 이력에 영구 박제한다.</li>
 * </ul>
 */
@RestController
@RequestMapping("/api/v1/inventories")
@RequiredArgsConstructor
public class InventoryController {

    private static final int MAX_PAGE_SIZE = 100;
    private final InventoryService inventoryService;

    /**
     * 전체 실시간 가용 재고 현황 목록 조회.
     */
    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'WORKER')")
    public ApiResponse<List<InventoryResponse>> getInventories() {
        return ApiResponse.success(inventoryService.getAllInventories());
    }

    /**
     * 특정 재고 원장 단건 상세 조회.
     */
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'WORKER')")
    public ApiResponse<InventoryResponse> getInventory(@PathVariable Long id) {
        return ApiResponse.success(inventoryService.getInventoryById(id));
    }

    /**
     * 자재/부품 입고(Receive) 처리 API.
     * 원자적 트랜잭션 하에서 기존 재고 누적 또는 신규 재고 행 생성을 수행하며, 입고 수불 이력(INBOUND)을 기록한다.
     */
    @PostMapping("/{id}/receive")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<InventoryResponse> receiveStock(
            @PathVariable Long id,
            @Valid @RequestBody StockReceiveRequest request,
            @AuthenticationPrincipal UserPrincipal userPrincipal) {

        String workerId = resolveWorkerId(userPrincipal);
        // Note: 서비스 구현에 따라 receiveStock(request, workerId) 호출
        Inventory inventory = inventoryService.receiveStock(id, request, workerId);
        return ApiResponse.success("자재 입고 처리가 정상적으로 완료되었습니다.", InventoryResponse.from(inventory));
    }

    /**
     * 생산 투입/출고(Issue) 처리 API.
     * 가용 재고 차감, 낙관적 락(Optimistic Lock) 동시성 검증 및 출고 수불 이력(ISSUED)을 기록한다.
     */
    @PostMapping("/{id}/issue")
    @PreAuthorize("hasAnyRole('ADMIN', 'WORKER')")
    public ApiResponse<InventoryResponse> issueStock(
            @PathVariable Long id,
            @Valid @RequestBody StockIssueRequest request,
            @AuthenticationPrincipal UserPrincipal userPrincipal) {

        String workerId = resolveWorkerId(userPrincipal);
        Inventory inventory = inventoryService.issueStock(id, request, workerId);
        return ApiResponse.success("자재 출고 처리가 정상적으로 완료되었습니다.", InventoryResponse.from(inventory));
    }

    /**
     * 관리자 전용 정기/수시 재고 실사 차이 조정(Adjustment) API.
     */
    @PostMapping("/{id}/adjust")
    @PreAuthorize("hasRole('ADMIN')")
    public ApiResponse<InventoryResponse> adjustStock(
            @PathVariable Long id,
            @Valid @RequestBody StockAdjustRequest request,
            @AuthenticationPrincipal UserPrincipal userPrincipal) {

        String workerId = resolveWorkerId(userPrincipal);
        Inventory inventory = inventoryService.adjustStock(id, request.getTargetQty(), workerId, request.getReason());
        return ApiResponse.success("재고 실사 조정이 정상적으로 완료되었습니다.", InventoryResponse.from(inventory));
    }

    /**
     * 특정 재고 원장의 수불 감사 이력 페이징 조회 API.
     * DoS 방어를 위해 최대 페이지 크기를 100건으로 강제 캡핑(Clamping)한다.
     */
    @GetMapping("/{id}/histories")
    @PreAuthorize("hasAnyRole('ADMIN', 'WORKER')")
    public ApiResponse<Page<InventoryHistoryResponse>> getInventoryHistories(
            @PathVariable Long id,
            @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {

        Pageable safePageable = pageable.getPageSize() > MAX_PAGE_SIZE
                ? PageRequest.of(pageable.getPageNumber(), MAX_PAGE_SIZE, pageable.getSort())
                : pageable;

        Page<InventoryHistoryResponse> histories = inventoryService.getHistories(id, safePageable);
        return ApiResponse.success(histories);
    }

    /**
     * 인증 주체로부터 작업자 사번(Worker ID)을 추출하는 널-세이프 헬퍼 메서드.
     */
    private String resolveWorkerId(UserPrincipal userPrincipal) {
        return userPrincipal != null ? userPrincipal.getUsername() : "SYSTEM";
    }
}