# [백엔드 설계서] Spring Boot 3 엔티티 & REST API 명세서

---

## 1. 백엔드 아키텍처 및 패키지 구조

Spring Boot 3.x (Java 21) 기반으로 도메인 주도 계층형 아키텍처(Layered Architecture)를 적용합니다.

```
com.flowmes
 ├── global
 │    ├── common        # 공통 응답 객체 (ApiResponse), 페이징 DTO
 │    ├── config        # WebMvcConfig(CORS), SecurityConfig, SwaggerConfig
 │    ├── error         # GlobalExceptionHandler, 커스텀 비즈니스 예외(ErrorCode)
 │    └── entity        # BaseTimeEntity (생성일시, 수정일시 공통 감사)
 ├── domain
 │    ├── item          # Item(품목), ItemController, ItemService, ItemRepository
 │    ├── bom           # Bom(BOM 구조), BomController, BomService
 │    ├── routing       # Routing, RoutingStep
 │    ├── order         # Order, OrderHistory, OrderController, OrderService
 │    ├── workorder     # WorkOrder, WorkExecution, DowntimeLog (POP 실적)
 │    ├── inventory     # Inventory, InventoryService
 │    ├── shipment      # Shipment, ShipmentService
 │    └── monitoring    # DashboardController, MonitoringService (부하율, KPI)
```

---

## 2. JPA 엔티티 설계 원칙

1. **연관관계 지연 로딩 (`FetchType.LAZY`) 필수 적용**:
   * 레거시에서 발생했던 N+1 쿼리 성능 문제를 방지하기 위해 모든 `@ManyToOne`, `@OneToOne` 관계는 기본적으로 `LAZY`로 설정합니다.
2. **Setter 사용 지양 및 비즈니스 메서드 캡슐화**:
   * 엔티티의 무분별한 상태 변경을 막기 위해 무분별한 `@Setter`를 배제하고, `cancel()`, `complete()`, `startWork()` 등 의미 있는 도메인 비즈니스 메서드를 정의합니다.
3. **공통 감사 엔티티 (`BaseTimeEntity`)**:
   * 모든 테이블에 공통으로 필요한 `createdAt`, `updatedAt`을 JPA Auditing(`@EntityListeners(AuditingEntityListener.class)`)으로 자동화합니다.

```java
// BaseTimeEntity 예시
@Getter
@MappedSuperclass
@EntityListeners(AuditingEntityListener.class)
public abstract class BaseTimeEntity {
    @CreatedDate
    @Column(updatable = false)
    private LocalDateTime createdAt;

    @LastModifiedDate
    private LocalDateTime updatedAt;
}
```

---

## 3. 공통 API 응답 규격 (Common Response Format)

모든 REST API 응답은 일관된 JSON 래퍼(Wrapper) 구조를 반환하여 프론트엔드에서의 예외 처리와 데이터 파싱을 표준화합니다.

### 성공 응답 포맷 (HTTP 200 / 201)
```json
{
  "success": true,
  "code": 200,
  "message": "요청이 성공적으로 처리되었습니다.",
  "data": { ... }
}
```

### 실패/에러 응답 포맷 (HTTP 400 / 404 / 500)
```json
{
  "success": false,
  "code": 400,
  "errorCode": "INVALID_STOCK_QUANTITY",
  "message": "현재 가용 재고보다 많은 수량을 출하할 수 없습니다.",
  "errors": []
}
```

---

## 4. 핵심 도메인별 REST API 명세서

### 4.1 기준정보 관리 API (Items & Routings)

| Method | Endpoint | 설명 | 요청 Body / Param | 응답 Data |
| :--- | :--- | :--- | :--- | :--- |
| `GET` | `/api/v1/items` | 품목 목록 조회 (페이징/검색) | `page`, `size`, `type`, `keyword` | `Page<ItemSummaryResponse>` |
| `POST` | `/api/v1/items` | 신규 품목 등록 | `ItemCreateRequest` (코드, 명칭, 규격 등) | `ItemResponse` (생성된 ID) |
| `GET` | `/api/v1/items/{id}/routing`| 특정 품목의 공정 라우팅 조회 | Path: `id` | `RoutingDetailResponse` (공정단계 리스트) |
| `POST` | `/api/v1/routings` | 공정 라우팅 및 표준공수 등록 | `RoutingCreateRequest` (공정순서, 설비, TactTime) | `RoutingResponse` |

---

### 4.2 수주 및 작업지시 관리 API (Orders & Work Orders)

| Method | Endpoint | 설명 | 요청 Body / Param | 응답 Data |
| :--- | :--- | :--- | :--- | :--- |
| `GET` | `/api/v1/orders` | 수주 목록 조회 | `startDate`, `endDate`, `status` | `List<OrderResponse>` |
| `POST` | `/api/v1/orders` | 단건 수주 등록 | `OrderCreateRequest` (품목, 거래처, 수량, 납기일) | `OrderResponse` (채번된 수주번호) |
| `POST` | `/api/v1/orders/excel` | 엑셀 일괄 수주 업로드 | `multipart/form-data` (Excel 파일) | `BatchUploadResult` (성공/실패 건수) |
| `POST` | `/api/v1/orders/{id}/work-orders` | 수주 건 기반 작업지시서 발행 | Path: `id` (수주 ID) | `List<WorkOrderResponse>` (공정별 지시) |
| `GET` | `/api/v1/work-orders` | 작업지시 목록/현황 조회 | `status`, `machineId`, `date` | `List<WorkOrderSummary>` |

---

### 4.3 현장단말기(POP) 작업 실적 API (Shopfloor Execution)

현장 단말기(태블릿/터치패드)에서 빈번하게 호출되는 핵심 트랜잭션 API입니다.

| Method | Endpoint | 설명 | 요청 Body / Param | 비즈니스 로직 |
| :--- | :--- | :--- | :--- | :--- |
| `POST` | `/api/v1/pop/start` | **공정 착공 (START)** | `{ "workOrderId": 12, "workerId": "EMP001" }` | 상태를 `RUNNING`으로 변경, 시작 시각 기록 |
| `POST` | `/api/v1/pop/pause` | **일시정지 (PAUSE)** | `{ "executionId": 45, "pauseReason": "MACHINE_BREAK" }` | `tb_downtime_log` 생성, 상태 `PAUSED` |
| `POST` | `/api/v1/pop/resume` | **작업 재개 (RESUME)** | `{ "executionId": 45 }` | 비가동 종료 시각 기록 및 비가동시간 누적 합산 |
| `POST` | `/api/v1/pop/complete` | **공정 완료 (COMPLETE)** | `{ "executionId": 45, "goodQty": 98, "defectQty": 2, "defectCode": "SCRATCH" }` | 양품/불량 수량 저장, **최종 공정일 경우 완제품 창고 자동 입고** |

---

### 4.4 재고 및 출하 관리 API (Inventory & Shipment)

| Method | Endpoint | 설명 | 핵심 비즈니스 룰 및 트랜잭션 |
| :--- | :--- | :--- | :--- |
| `GET` | `/api/v1/inventory` | 현재고 현황 조회 | 창고별, 품목별 재고 및 안전재고 부족 여부 플래그 제공 |
| `POST` | `/api/v1/shipments` | **출하 등록 (재고 차감)** | `@Transactional` 적용: 가용 재고 검증 → 출하 이력 생성 → **재고 원장 실시간 차감** |
| `POST` | `/api/v1/shipments/{id}/cancel` | **출하 취소 (재고 롤백)** | `@Transactional` 적용: 출하 상태 취소 변경 → **차감되었던 재고 수량 즉시 복구(Rollback)** |

---

### 4.5 생산성 분석 & 모니터링 API (Analytics & Dashboard)

| Method | Endpoint | 설명 | 산출 데이터 |
| :--- | :--- | :--- | :--- |
| `GET` | `/api/v1/monitoring/dashboard` | 종합 현황판 KPI | 금일 목표 대비 생산율, 가동 설비 수, 금일 불량률 |
| `GET` | `/api/v1/monitoring/machine-load` | 설비별 부하율 분석 | 설비별 1일 가동가능시간 대비 잔여 작업지시 소요공수 비율 |
| `GET` | `/api/v1/monitoring/defect-summary` | 불량 원인 분석 (파레토) | 기간별 불량 유형(치수불량, 조립불량, 자재불량 등) 순위 집계 |
