# 재고(Inventory) API 테스트 케이스

## 1. 테스트 개요

| 항목 | 내용 |
|---|---|
| 대상 | 실시간 가용 재고 원장, 낙관적 락(Optimistic Lock) 동시성 제어, 수불 감사 이력(Audit Trail) 및 RBAC 인가 |
| 도구 | Postman (수동 및 동시성 테스트) |
| 서버 | `http://localhost:8080` (Postman 환경변수: `{{baseUrl}}`) |
| 프로필 | `dev` (H2 인메모리 DB, `DataInitializer` 시드 데이터 사용) |
| 테스트 일자 | 2026-11-17 |
| 테스터 | 박승희 (스마트제조혁신팀) |

### 테스트 계정 및 초기 시드 데이터 (dev 전용)

#### 1) 사용자 계정
| 사번 (Postman 환경변수) | 비밀번호 (Postman 환경변수) | 권한 | 소속 공장 | 용도 |
|---|---|---|---|---|
| `{{testWorkerId}}` (`EMP-9612`) | `{{testPassword}}` (`1234`) | `ROLE_ADMIN` | `PLANT-ULSAN` | 입고/출고/실사조정/이력조회 전체 권한 |
| `EMP-1001` | `{{testPassword}}` (`1234`) | `ROLE_WORKER` | `PLANT-CHANGWON` | 조회 및 출고 권한 (입고/실사조정 시 403 차단 대상) |

#### 2) 초기 재고 시드 데이터 (`DataInitializer.java`)
| 재고 ID (`inventoryId`) | 품목 코드 | 품목명 | 보관 창고 | 초기 가용 재고 | 안전 재고 |
|---|---|---|---|---|---|
| **`1`** | `SPINDLE-SHAFT-200` | 정밀 고속 스핀들 샤프트 | `WH-MAIN` | **`120.00`** | `50.00` |

---

### 판정(상태) 정의

| 판정 | 의미 |
|---|---|
| `PASS` | 예상 결과와 실제 결과가 일치 |
| `FAIL` | 예상 결과와 실제 결과가 불일치 (발견된 이슈에 원인 기록) |
| `NOT RUN` | 아직 실행하지 않음 |
| `BLOCKED` | 선행 기능 미구현 등으로 실행 불가 |

---

### Postman 공통 사전 설정 (Pre-requisites)

1. **로그인 세션 확보**: 
   - `POST {{baseUrl}}/api/v1/auth/login` (Body: `{"workerId":"{{testWorkerId}}", "password":"{{testPassword}}"}`) 호출
   - 응답 쿠키 `access_token` 자동 저장 확인
2. **CSRF 토큰 헤더 적용**:
   - `GET {{baseUrl}}/api/v1/auth/csrf` 호출 후 발급된 **`XSRF-TOKEN` 쿠키의 원본 값** 복사
   - 모든 상태 변경 요청(`POST`)에 공통 헤더 추가:
     - `X-XSRF-TOKEN: {XSRF-TOKEN 쿠키 원본 값}`
     - `Content-Type: application/json`

---

## 2. 테스트 케이스 요약

| ID | 카테고리 | 테스트 케이스명 | 권한 | 예상 HTTP | 상태 |
|---|---|---|---|---|---|
| **INV-001** | 정상 조회 | 전체 실시간 가용 재고 목록 조회 | `ROLE_ADMIN` / `ROLE_WORKER` | `200 OK` | NOT RUN |
| **INV-002** | 정상 조회 | 특정 재고 단건 상세 조회 | `ROLE_ADMIN` / `ROLE_WORKER` | `200 OK` | NOT RUN |
| **INV-003** | 정상 입고 | 원자재/부품 입고(Receive) 처리 및 수불 이력 적재 | `ROLE_ADMIN` | `200 OK` | NOT RUN |
| **INV-004** | 정상 출고 | 생산 현장 자재 출고(Issue) 처리 및 잔여 재고 갱신 | `ROLE_ADMIN` / `ROLE_WORKER` | `200 OK` | NOT RUN |
| **INV-005** | 정상 실사 | 관리자 전용 정기 재고 실사 차이 조정(Adjustment) | `ROLE_ADMIN` | `200 OK` | NOT RUN |
| **INV-006** | 정상 이력 | 수불 감사 이력(Audit Trail) 페이징 조회 및 N+1 방어 | `ROLE_ADMIN` / `ROLE_WORKER` | `200 OK` | NOT RUN |
| **INV-007** | 도메인 가드 | 가용 재고 초과 출고 요청 차단 (음수 재고 방어) | `ROLE_WORKER` | `409 Conflict` | NOT RUN |
| **INV-008** | 유효성 검증 | 출고/입고 수량 0 또는 음수 입력 차단 | `ROLE_ADMIN` | `400 Bad Request` | NOT RUN |
| **INV-009** | 예외 처리 | 존재하지 않는 재고 ID 단건 조회/출고 시도 | `ROLE_ADMIN` | `404 Not Found` | NOT RUN |
| **INV-010** | RBAC 보안 | 일반 작업자(ROLE_WORKER)의 관리자 전용 입고 API 호출 차단 | `ROLE_WORKER` | `403 Forbidden` | NOT RUN |
| **INV-011** | 동시성 락 | 낙관적 락(Optimistic Lock) 동시 출고 경합 충돌 방어 | `ROLE_ADMIN` / `ROLE_WORKER` | `409 Conflict` | NOT RUN |

---

## 3. 상세 테스트 케이스 명세

### INV-001: 전체 실시간 가용 재고 목록 조회

- **설명**: 공장 대시보드 및 키오스크 연동을 위해 전체 품목의 현재 재고 수량 및 안전 재고 상태를 DTO 리스트로 조회한다.
- **사전 조건**: 관리자 또는 작업자로 로그인 완료
- **요청**:
  ```http
  GET {{baseUrl}}/api/v1/inventories
  ```
- **예상 결과**:
  - HTTP 상태 코드: `200 OK`
  - 응답 본문 `success: true`
  - `data` 배열 내 `inventoryId: 1`, `itemCode: "SPINDLE-SHAFT-200"`, `currentQty: 120.00`, `isUnderSafetyStock: false` 확인
- **실제 결과**:
  ```json
  (테스트 실행 후 응답 기록)
  ```
- **판정**: NOT RUN

---

### INV-002: 특정 재고 단건 상세 조회

- **설명**: 특정 재고 ID(1번)의 상세 스냅샷 정보를 안전하게 캡슐화된 `InventoryResponse` DTO로 조회한다.
- **사전 조건**: 로그인 완료
- **요청**:
  ```http
  GET {{baseUrl}}/api/v1/inventories/1
  ```
- **예상 결과**:
  - HTTP 상태 코드: `200 OK`
  - 응답 본문 내 `inventoryId: 1`, `warehouseCode: "WH-MAIN"`, `safetyStockQty: 50.00` 반환 확인
- **실제 결과**:
  ```json
  (테스트 실행 후 응답 기록)
  ```
- **판정**: NOT RUN

---

### INV-003: 원자재/부품 입고(Receive) 처리 및 수불 이력 적재

- **설명**: 1번 재고에 30개를 추가 입고한다. 가용 재고가 120 -> 150으로 증가하고, `INBOUND` 수불 이력이 원자적으로 기록되어야 한다.
- **사전 조건**: 관리자(`ROLE_ADMIN`, `EMP-9612`) 로그인 완료
- **요청**:
  ```http
  POST {{baseUrl}}/api/v1/inventories/1/receive
  Content-Type: application/json
  X-XSRF-TOKEN: {{xsrfToken}}

  {
    "quantity": 30.00,
    "referenceNo": "REC-20261117-001",
    "reason": "정밀 샤프트 정상 입고 검수 완료"
  }
  ```
- **예상 결과**:
  - HTTP 상태 코드: `200 OK`
  - `data.currentQty: 150.00`
  - `data.isUnderSafetyStock: false`
- **실제 결과**:
  ```json
  (테스트 실행 후 응답 기록)
  ```
- **판정**: NOT RUN

---

### INV-004: 생산 현장 자재 출고(Issue) 처리 및 잔여 재고 갱신

- **설명**: 생산 공정 투입을 위해 1번 재고에서 40개를 출고한다. 가용 재고가 150 -> 110으로 차감되고, `ISSUED` 수불 이력이 기록되어야 한다.
- **사전 조건**: 작업자(`ROLE_WORKER`, `EMP-1001`) 또는 관리자 로그인 완료
- **요청**:
  ```http
  POST {{baseUrl}}/api/v1/inventories/1/issue
  Content-Type: application/json
  X-XSRF-TOKEN: {{xsrfToken}}

  {
    "quantity": 40.00,
    "referenceNo": "WO-20261117-005",
    "reason": "1공정 가공 라인 투입 불출"
  }
  ```
- **예상 결과**:
  - HTTP 상태 코드: `200 OK`
  - `data.currentQty: 110.00`
  - 수불 트랜잭션 정상 커밋
- **실제 결과**:
  ```json
  (테스트 실행 후 응답 기록)
  ```
- **판정**: NOT RUN

---

### INV-005: 관리자 전용 정기 재고 실사 차이 조정(Adjustment)

- **설명**: 실사 결과 실물이 95개로 확인되어 목표 수량을 95.00으로 강제 조정한다. 시스템은 15개 감소를 감지하고 `ADJUSTMENT_OUT` 이력을 자동 채번 전표와 함께 기록해야 한다.
- **사전 조건**: 관리자(`ROLE_ADMIN`) 로그인 완료
- **요청**:
  ```http
  POST {{baseUrl}}/api/v1/inventories/1/adjust
  Content-Type: application/json
  X-XSRF-TOKEN: {{xsrfToken}}

  {
    "targetQty": 95.00,
    "reason": "2026년 4분기 정기 실사 재고 감모 손실 반영"
  }
  ```
- **예상 결과**:
  - HTTP 상태 코드: `200 OK`
  - `data.currentQty: 95.00`
- **실제 결과**:
  ```json
  (테스트 실행 후 응답 기록)
  ```
- **판정**: NOT RUN

---

### INV-006: 수불 감사 이력(Audit Trail) 페이징 조회 및 N+1 방어

- **설명**: 1번 재고에서 발생한 입고(30개), 출고(40개), 실사조정(15개 차감)의 3건 이력이 생성일시 역순으로 정확히 조회되는지 확인한다. Fetch Join으로 품목 정보가 N+1 없이 한 번에 조회되어야 한다.
- **사전 조건**: 로그인 완료
- **요청**:
  ```http
  GET {{baseUrl}}/api/v1/inventories/1/histories?page=0&size=20
  ```
- **예상 결과**:
  - HTTP 상태 코드: `200 OK`
  - `data.content` 배열에 최신순으로 3건의 이력 확인:
    1. `transactionType: "ADJUSTMENT_OUT"`, `changeQty: 15.00`, `beforeQty: 110.00`, `afterQty: 95.00`
    2. `transactionType: "ISSUED"`, `changeQty: 40.00`, `beforeQty: 150.00`, `afterQty: 110.00`
    3. `transactionType: "INBOUND"`, `changeQty: 30.00`, `beforeQty: 120.00`, `afterQty: 150.00`
  - 모든 이력에 `workerId`가 실제 호출자의 사번으로 찍혀 있는지 확인
- **실제 결과**:
  ```json
  (테스트 실행 후 응답 기록)
  ```
- **판정**: NOT RUN

---

### INV-007: 가용 재고 초과 출고 요청 차단 (음수 재고 방어)

- **설명**: 현재 재고가 95개인 상태에서, 보유량보다 많은 100개를 출고 요청한다. 도메인 엔티티 가드가 동작하여 `InsufficientStockException`이 발생하고 트랜잭션이 즉시 롤백되어야 한다.
- **사전 조건**: 로그인 완료
- **요청**:
  ```http
  POST {{baseUrl}}/api/v1/inventories/1/issue
  Content-Type: application/json
  X-XSRF-TOKEN: {{xsrfToken}}

  {
    "quantity": 100.00,
    "referenceNo": "WO-OVER-001",
    "reason": "재고 초과 출고 테스트"
  }
  ```
- **예상 결과**:
  - HTTP 상태 코드: `409 Conflict`
  - 응답 본문:
    ```json
    {
      "success": false,
      "message": "재고가 부족합니다. (현재 재고: 95.00, 요청 수량: 100.00)"
    }
    ```
  - `tb_inventory`의 수량이 95개로 변함없이 보존됨을 확인
- **실제 결과**:
  ```json
  (테스트 실행 후 응답 기록)
  ```
- **판정**: NOT RUN

---

### INV-008: 출고/입고 수량 0 또는 음수 입력 차단

- **설명**: DTO 수준(`@DecimalMin("0.01")`) 및 엔티티 수준에서 0 이하 수량 입력을 선제 차단한다.
- **사전 조건**: 로그인 완료
- **요청**:
  ```http
  POST {{baseUrl}}/api/v1/inventories/1/issue
  Content-Type: application/json
  X-XSRF-TOKEN: {{xsrfToken}}

  {
    "quantity": -5.00,
    "referenceNo": "INVALID-QTY-001"
  }
  ```
- **예상 결과**:
  - HTTP 상태 코드: `400 Bad Request`
  - Bean Validation 에러 메시지 확인 ("출고 수량은 0보다 커야 합니다.")
- **실제 결과**:
  ```json
  (테스트 실행 후 응답 기록)
  ```
- **판정**: NOT RUN

---

### INV-009: 존재하지 않는 재고 ID 단건 조회/출고 시도

- **설명**: DB에 존재하지 않는 재고 ID(`99999`)로 조회 또는 출고를 시도할 때 `InventoryNotFoundException`이 발생하여 404를 반환하는지 검증한다.
- **사전 조건**: 로그인 완료
- **요청**:
  ```http
  GET {{baseUrl}}/api/v1/inventories/99999
  ```
- **예상 결과**:
  - HTTP 상태 코드: `404 Not Found`
  - 응답 본문 `success: false`, `message: "해당 재고를 찾을 수 없습니다. (ID: 99999)"`
- **실제 결과**:
  ```json
  (테스트 실행 후 응답 기록)
  ```
- **판정**: NOT RUN

---

### INV-010: 일반 작업자(ROLE_WORKER)의 관리자 전용 입고 API 호출 차단

- **설명**: 일반 현장 작업자 계정(`EMP-1001`, `ROLE_WORKER`)으로 로그인 후, 관리자 전용인 `POST /receive`를 호출했을 때 스프링 시큐리티 인가 가드가 403 Forbidden으로 차단하는지 검증한다.
- **사전 조건**: `EMP-1001` (작업자) 로그인 완료
- **요청**:
  ```http
  POST {{baseUrl}}/api/v1/inventories/1/receive
  Content-Type: application/json
  X-XSRF-TOKEN: {{xsrfToken}}

  {
    "quantity": 10.00,
    "referenceNo": "UNAUTHORIZED-REC-001"
  }
  ```
- **예상 결과**:
  - HTTP 상태 코드: `403 Forbidden`
  - 접근 거부 및 권한 부족 차단 확인
- **실제 결과**:
  ```json
  (테스트 실행 후 응답 기록)
  ```
- **판정**: NOT RUN

---

### INV-011: 낙관적 락(Optimistic Lock) 동시 출고 경합 충돌 방어

- **설명**: Postman Runner 또는 동시 비동기 스크립트를 사용하여 동일 재고(현재 95개)에 대해 버전 충돌을 유발한다.
  - 요청 A: 20개 출고
  - 요청 B: 20개 출고 (동일 시점 버전 0 기준)
- **예상 결과**:
  - 한 요청은 성공(`200 OK`)하여 잔여 수량이 75개가 됨
  - 경합에서 밀린 다른 요청은 `ObjectOptimisticLockingFailureException`에 의해 **`409 Conflict`**를 반환하며 안전하게 롤백됨
  - 재고 수량이 갱신 손실(Lost Update) 없이 정확하게 보존됨
- **실제 결과**:
  ```json
  (테스트 실행 후 응답 기록)
  ```
- **판정**: NOT RUN

