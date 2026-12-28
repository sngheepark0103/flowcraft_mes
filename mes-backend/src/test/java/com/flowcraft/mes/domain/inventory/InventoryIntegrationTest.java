package com.flowcraft.mes.domain.inventory;

import com.flowcraft.mes.domain.inventory.dto.StockAdjustRequest;
import com.flowcraft.mes.domain.inventory.dto.StockIssueRequest;
import com.flowcraft.mes.domain.inventory.dto.StockReceiveRequest;
import com.flowcraft.mes.domain.inventory.entity.Inventory;
import com.flowcraft.mes.domain.inventory.repository.InventoryHistoryRepository;
import com.flowcraft.mes.domain.inventory.repository.InventoryRepository;
import com.flowcraft.mes.global.BaseIntegrationTest;
import jakarta.persistence.EntityManager;
import jakarta.servlet.http.Cookie;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.orm.ObjectOptimisticLockingFailureException;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@DisplayName("[통합 QA] 재고(Inventory) 도메인 API 자동화 검증 (INV-001 ~ INV-011)")
class InventoryIntegrationTest extends BaseIntegrationTest {

        @Autowired
        private InventoryRepository inventoryRepository;

        @Autowired
        private InventoryHistoryRepository inventoryHistoryRepository;

        @Autowired
        private EntityManager entityManager;

        private Long targetInventoryId;

        @BeforeEach
        void setUp() {
                // DataInitializer가 등록한 초기 시드 재고 ID 동적 획득
                Inventory firstInventory = inventoryRepository.findAll().stream()
                                .findFirst()
                                .orElseThrow(() -> new IllegalStateException("초기 재고 시드 데이터가 존재하지 않습니다."));
                this.targetInventoryId = firstInventory.getId();
        }

        @Nested
        @DisplayName("1. 정상 조회 검증 (INV-001, INV-002)")
        class QueryTest {

                @Test
                @DisplayName("[INV-001] 전체 실시간 가용 재고 목록 조회 - N+1 방어 조인 조회 및 200 OK")
                void inv001_getInventories_Success() throws Exception {
                        Cookie authCookie = createAdminAuthCookie();

                        mockMvc.perform(get("/api/v1/inventories")
                                        .cookie(authCookie)
                                        .accept(MediaType.APPLICATION_JSON))
                                        .andDo(print())
                                        .andExpect(status().isOk())
                                        .andExpect(jsonPath("$.code").value(200))
                                        .andExpect(jsonPath("$.data", hasSize(greaterThanOrEqualTo(1))))
                                        .andExpect(jsonPath("$.data[0].itemCode").value("SPINDLE-SHAFT-200"))
                                        .andExpect(jsonPath("$.data[0].warehouseCode").value("WH-MAIN"));
                }

                @Test
                @DisplayName("[INV-002] 특정 재고 원장 단건 상세 조회 - 200 OK 반환")
                void inv002_getInventoryDetail_Success() throws Exception {
                        Cookie authCookie = createWorkerAuthCookie();

                        mockMvc.perform(get("/api/v1/inventories/{id}", targetInventoryId)
                                        .cookie(authCookie)
                                        .accept(MediaType.APPLICATION_JSON))
                                        .andDo(print())
                                        .andExpect(status().isOk())
                                        .andExpect(jsonPath("$.code").value(200))
                                        .andExpect(jsonPath("$.data.inventoryId").value(targetInventoryId))
                                        .andExpect(jsonPath("$.data.currentQty").value(120.0));
                }
        }

        @Nested
        @DisplayName("2. 정상 수불 및 실사 검증 (INV-003, INV-004, INV-005, INV-006)")
        class TransactionSuccessTest {

                @Test
                @DisplayName("[INV-003] 원자재/부품 입고(Receive) 처리 및 수불 이력 적재 - 200 OK")
                void inv003_receiveStock_Success() throws Exception {
                        Cookie authCookie = createAdminAuthCookie();
                        long beforeHistoryCount = inventoryHistoryRepository.count();

                        StockReceiveRequest request = StockReceiveRequest.builder()
                                        .quantity(new BigDecimal("30.00"))
                                        .reason("정기 구매 발주 입고")
                                        .referenceNo("PO-202611-001")
                                        .build();

                        mockMvc.perform(post("/api/v1/inventories/{id}/receive", targetInventoryId)
                                        .cookie(authCookie)
                                        .header(CSRF_HEADER_NAME, "test-csrf-token")
                                        .cookie(new Cookie(CSRF_COOKIE_NAME, "test-csrf-token"))
                                        .contentType(MediaType.APPLICATION_JSON)
                                        .content(objectMapper.writeValueAsString(request)))
                                        .andDo(print())
                                        .andExpect(status().isOk())
                                        .andExpect(jsonPath("$.code").value(200))
                                        .andExpect(jsonPath("$.data.currentQty").value(150.0)); // 120 + 30 = 150

                        Inventory updated = inventoryRepository.findById(targetInventoryId).orElseThrow();
                        assertThat(updated.getCurrentQty()).isEqualByComparingTo("150.00");
                        assertThat(inventoryHistoryRepository.count()).isEqualTo(beforeHistoryCount + 1);
                }

                @Test
                @DisplayName("[INV-004] 생산 현장 자재 출고(Issue) 처리 및 잔여 재고 갱신 - 200 OK")
                void inv004_issueStock_Success() throws Exception {
                        Cookie workerCookie = createWorkerAuthCookie();

                        StockIssueRequest request = StockIssueRequest.builder()
                                        .quantity(new BigDecimal("20.00"))
                                        .reason("가공 1라인 작업지시 불출")
                                        .referenceNo("WO-202611-099")
                                        .build();

                        mockMvc.perform(post("/api/v1/inventories/{id}/issue", targetInventoryId)
                                        .cookie(workerCookie)
                                        .header(CSRF_HEADER_NAME, "test-csrf-token")
                                        .cookie(new Cookie(CSRF_COOKIE_NAME, "test-csrf-token"))
                                        .contentType(MediaType.APPLICATION_JSON)
                                        .content(objectMapper.writeValueAsString(request)))
                                        .andDo(print())
                                        .andExpect(status().isOk())
                                        .andExpect(jsonPath("$.code").value(200))
                                        .andExpect(jsonPath("$.data.currentQty").value(100.0)); // 120 - 20 = 100
                }

                @Test
                @DisplayName("[INV-005] 관리자 전용 정기 재고 실사 차이 조정(Adjustment) - 200 OK")
                void inv005_adjustStock_Success() throws Exception {
                        Cookie adminCookie = createAdminAuthCookie();

                        StockAdjustRequest request = new StockAdjustRequest(
                                        new BigDecimal("80.00"), // 실사 카운트 80개로 강제 조정
                                        "2026년 4분기 정기 재고 실사 차이 반영");

                        mockMvc.perform(post("/api/v1/inventories/{id}/adjust", targetInventoryId)
                                        .cookie(adminCookie)
                                        .header(CSRF_HEADER_NAME, "test-csrf-token")
                                        .cookie(new Cookie(CSRF_COOKIE_NAME, "test-csrf-token"))
                                        .contentType(MediaType.APPLICATION_JSON)
                                        .content(objectMapper.writeValueAsString(request)))
                                        .andDo(print())
                                        .andExpect(status().isOk())
                                        .andExpect(jsonPath("$.code").value(200))
                                        .andExpect(jsonPath("$.data.currentQty").value(80.0));
                }

                @Test
                @DisplayName("[INV-006] 수불 감사 이력(Audit Trail) 페이징 조회 및 N+1 방어 - 200 OK")
                void inv006_getHistories_Success() throws Exception {
                        Cookie workerCookie = createWorkerAuthCookie();

                        mockMvc.perform(get("/api/v1/inventories/{id}/histories", targetInventoryId)
                                        .param("page", "0")
                                        .param("size", "10")
                                        .cookie(workerCookie)
                                        .accept(MediaType.APPLICATION_JSON))
                                        .andDo(print())
                                        .andExpect(status().isOk())
                                        .andExpect(jsonPath("$.code").value(200))
                                        .andExpect(jsonPath("$.data.content").isArray());
                }
        }

        @Nested
        @DisplayName("3. 무결성 가드 및 예외 처리 검증 (INV-007, INV-008, INV-009, INV-010, INV-011)")
        class ExceptionAndSecurityTest {

                @Test
                @DisplayName("[INV-007] 가용 재고 초과 출고 요청 차단 (음수 재고 방어) - 409 Conflict")
                void inv007_issueStock_InsufficientStock_Conflict() throws Exception {
                        Cookie adminCookie = createAdminAuthCookie();

                        StockIssueRequest request = StockIssueRequest.builder()
                                        .quantity(new BigDecimal("999.00")) // 현재고 120개 초과 요청
                                        .reason("과도한 수량 출하 요청")
                                        .build();

                        mockMvc.perform(post("/api/v1/inventories/{id}/issue", targetInventoryId)
                                        .cookie(adminCookie)
                                        .header(CSRF_HEADER_NAME, "test-csrf-token")
                                        .cookie(new Cookie(CSRF_COOKIE_NAME, "test-csrf-token"))
                                        .contentType(MediaType.APPLICATION_JSON)
                                        .content(objectMapper.writeValueAsString(request)))
                                        .andDo(print())
                                        .andExpect(status().isConflict())
                                        .andExpect(jsonPath("$.code").value(409))
                                        .andExpect(jsonPath("$.message", containsString("가용 재고가 부족합니다")));
                }

                @Test
                @DisplayName("[INV-008] 출고/입고 수량 0 또는 음수 입력 차단 - 400 Bad Request")
                void inv008_issueStock_InvalidQuantity_BadRequest() throws Exception {
                        Cookie adminCookie = createAdminAuthCookie();

                        StockIssueRequest request = StockIssueRequest.builder()
                                        .quantity(new BigDecimal("-10.00")) // 음수 수량 조작
                                        .reason("음수 수량 조작 요청")
                                        .build();

                        mockMvc.perform(post("/api/v1/inventories/{id}/issue", targetInventoryId)
                                        .cookie(adminCookie)
                                        .header(CSRF_HEADER_NAME, "test-csrf-token")
                                        .cookie(new Cookie(CSRF_COOKIE_NAME, "test-csrf-token"))
                                        .contentType(MediaType.APPLICATION_JSON)
                                        .content(objectMapper.writeValueAsString(request)))
                                        .andDo(print())
                                        .andExpect(status().isBadRequest());
                }

                @Test
                @DisplayName("[INV-009] 존재하지 않는 재고 ID 단건 조회/출고 시도 - 404 Not Found")
                void inv009_notFoundInventory_NotFound() throws Exception {
                        Cookie adminCookie = createAdminAuthCookie();
                        Long nonExistentId = 999999L;

                        mockMvc.perform(get("/api/v1/inventories/{id}", nonExistentId)
                                        .cookie(adminCookie)
                                        .accept(MediaType.APPLICATION_JSON))
                                        .andDo(print())
                                        .andExpect(status().isNotFound())
                                        .andExpect(jsonPath("$.code").value(404));
                }

                @Test
                @DisplayName("[INV-010] 일반 작업자(ROLE_WORKER)의 관리자 전용 입고 API 호출 차단 - 403 Forbidden")
                void inv010_receiveStock_WorkerForbidden() throws Exception {
                        Cookie workerCookie = createWorkerAuthCookie();

                        StockReceiveRequest request = StockReceiveRequest.builder()
                                        .quantity(new BigDecimal("10.00"))
                                        .reason("작업자 권한 밖 입고 시도")
                                        .build();

                        mockMvc.perform(post("/api/v1/inventories/{id}/receive", targetInventoryId)
                                        .cookie(workerCookie)
                                        .header(CSRF_HEADER_NAME, "test-csrf-token")
                                        .cookie(new Cookie(CSRF_COOKIE_NAME, "test-csrf-token"))
                                        .contentType(MediaType.APPLICATION_JSON)
                                        .content(objectMapper.writeValueAsString(request)))
                                        .andDo(print())
                                        .andExpect(status().isForbidden());
                }

                @Test
                @DisplayName("[INV-011] 낙관적 락(Optimistic Lock) 버전 충돌 감지 검증 - 409 Conflict")
                void inv011_optimisticLock_Conflict() {
                        // 1. 첫 번째 트랜잭션 주체: inv1을 읽은 뒤 1차 캐시에서 분리(Detach)하여 구버전 상태로 보존
                        Inventory inv1 = inventoryRepository.findById(targetInventoryId).orElseThrow();
                        entityManager.detach(inv1);

                        // 2. 두 번째 트랜잭션 주체: inv2가 먼저 재고를 차감하고 DB에 커밋 -> DB 버전이 0에서 1로 상승
                        Inventory inv2 = inventoryRepository.findById(targetInventoryId).orElseThrow();
                        inv2.deductStock(new BigDecimal("10.00"));
                        inventoryRepository.saveAndFlush(inv2);

                        // 3. 구버전(version 0)을 쥐고 있던 inv1이 뒤늦게 저장을 시도하면
                        // ObjectOptimisticLockingFailureException 발생
                        inv1.deductStock(new BigDecimal("10.00"));
                        org.junit.jupiter.api.Assertions.assertThrows(
                                        ObjectOptimisticLockingFailureException.class,
                                        () -> inventoryRepository.saveAndFlush(inv1));
                }
        }
}