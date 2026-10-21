# [데이터베이스 설계서] 표준 스마트 제조 MES DB 스키마 & ERD

---

## 1. 데이터 모델링 개요 (Database Modeling Overview)

* **목표**: 
  * 항공 특화 복합 컬럼 및 레거시 종속성을 제거하고, **범용 정밀가공·조립 제조업에 최적화된 3정규형(3NF) 표준 스키마** 구축
  * 상태(State)와 이력(History)의 명확한 분리 설계를 통한 데이터 감사 추적성(Audit Trail) 확보
  * Spring Boot JPA(Hibernate) Entity와 1:1로 매핑 가능한 표준 Naming Convention 준수

---

## 2. 전체 엔티티 관계도 (Mermaid ERD)

```mermaid
erDiagram
    TB_ITEM ||--o{ TB_BOM : "Parent Item"
    TB_ITEM ||--o{ TB_BOM : "Child Material"
    TB_ITEM ||--o{ TB_ROUTING : "has"
    TB_ROUTING ||--|{ TB_ROUTING_STEP : "consists of"
    TB_PROCESS ||--o{ TB_ROUTING_STEP : "referenced in"
    TB_MACHINE ||--o{ TB_ROUTING_STEP : "allocated to"

    TB_ITEM ||--o{ TB_ORDER : "ordered"
    TB_ORDER ||--o{ TB_ORDER_HISTORY : "tracks"
    TB_ORDER ||--|{ TB_WORK_ORDER : "generates"

    TB_WORK_ORDER ||--|{ TB_WORK_EXECUTION : "executes"
    TB_WORK_EXECUTION ||--o{ TB_DOWNTIME_LOG : "has pause logs"

    TB_ITEM ||--o{ TB_INVENTORY : "stored in"
    TB_ORDER ||--o{ TB_SHIPMENT : "ships"
    TB_INVENTORY ||--o{ TB_SHIPMENT : "deducts stock"

    TB_ITEM {
        bigint id PK
        varchar item_code UK "품목코드"
        varchar item_name "품목명"
        varchar item_type "완제품/반제품/원자재"
        varchar spec "규격"
        varchar unit "단위(EA, kg)"
        decimal safety_stock "안전재고"
    }

    TB_BOM {
        bigint id PK
        bigint parent_item_id FK "모품목 ID"
        bigint child_item_id FK "자품목 ID"
        decimal required_qty "소요량"
        int bom_rev "BOM 리비전"
    }

    TB_ROUTING {
        bigint id PK
        bigint item_id FK "품목 ID"
        varchar routing_name "라우팅명"
        int routing_rev "리비전"
        boolean is_active "사용여부"
    }

    TB_ROUTING_STEP {
        bigint id PK
        bigint routing_id FK "라우팅 ID"
        int step_seq "공정순서"
        bigint process_id FK "공정 ID"
        bigint machine_id FK "지정설비 ID"
        int standard_tact_time "표준공수(분)"
    }

    TB_ORDER {
        bigint id PK
        varchar order_no UK "수주번호"
        bigint item_id FK "주문품목 ID"
        varchar customer_name "거래처"
        decimal order_qty "수주수량"
        date order_date "수주일"
        date due_date "납기일"
        varchar order_status "수주상태코드"
    }

    TB_WORK_ORDER {
        bigint id PK
        varchar work_order_no UK "작업지시번호"
        bigint order_id FK "수주 ID"
        bigint routing_step_id FK "공정단계 ID"
        decimal plan_qty "지시수량"
        varchar wo_status "지시상태(READY/RUNNING/DONE)"
        datetime scheduled_start "계획시작일시"
    }

    TB_WORK_EXECUTION {
        bigint id PK
        bigint work_order_id FK "작업지시 ID"
        varchar worker_id "작업자"
        datetime start_at "착공일시"
        datetime end_at "완료일시"
        decimal good_qty "양품수량"
        decimal defect_qty "불량수량"
        varchar defect_reason "불량사유"
        varchar execution_status "실적상태"
    }

    TB_INVENTORY {
        bigint id PK
        bigint item_id FK "품목 ID"
        varchar warehouse_code "창고/로케이션"
        decimal current_qty "현재고"
        decimal allocated_qty "예약수량"
    }

    TB_SHIPMENT {
        bigint id PK
        varchar shipment_no UK "출하번호"
        bigint order_id FK "수주 ID"
        bigint item_id FK "품목 ID"
        decimal ship_qty "출하수량"
        datetime shipped_at "출하일시"
        varchar ship_status "출하상태"
    }
```

---

## 3. 핵심 테이블 상세 명세서 (Table Specifications)

### 3.1 품목 마스터 (`tb_item`)
* **설명**: 생산 및 조립에 투입되는 완제품, 반제품, 원자재를 통합 관리하는 기본 테이블.

| 컬럼명 | 물리 타입 | NULL 허용 | Key | 한글 설명 및 제약조건 |
| :--- | :--- | :---: | :---: | :--- |
| `id` | BIGINT | N | **PK** | 품목 고유 식별자 (Auto-Increment) |
| `item_code` | VARCHAR(50) | N | **UK** | 품목 코드 (중복 불가) |
| `item_name` | VARCHAR(150) | N | - | 품목 명칭 |
| `item_type` | VARCHAR(30) | N | **IDX** | 구분 (`PRODUCT`: 완제품, `SEMI`: 반제품, `RAW`: 원자재) |
| `spec` | VARCHAR(255) | Y | - | 규격 사양 (예: 150 x 200 x 10T) |
| `unit` | VARCHAR(20) | N | - | 기본 단위 (`EA`, `KG`, `M` 등, Default: 'EA') |
| `safety_stock` | DECIMAL(12,2) | N | - | 적정 안전 재고 수량 (Default: 0.00) |
| `unit_cost` | DECIMAL(15,2) | N | - | 기준 단가 (Default: 0.00) |
| `remark` | VARCHAR(500) | Y | - | 비고 |
| `created_at` | DATETIME | N | - | 생성 일시 (Default: CURRENT_TIMESTAMP) |
| `updated_at` | DATETIME | N | - | 수정 일시 (ON UPDATE CURRENT_TIMESTAMP) |

---

### 3.2 수주 정보 (`tb_order`) & 이력 (`tb_order_history`)
* **설명**: 고객 발주 정보를 기록하고 수주 상태(`RECEIVED` → `PLANNED` → `PRODUCING` → `COMPLETED` → `SHIPPED`) 변경 이력을 별도로 추적.

| 컬럼명 (`tb_order`) | 물리 타입 | NULL 허용 | Key | 한글 설명 및 제약조건 |
| :--- | :--- | :---: | :---: | :--- |
| `id` | BIGINT | N | **PK** | 수주 고유 ID |
| `order_no` | VARCHAR(50) | N | **UK** | 수주 채번 번호 (예: `ORD-20261021-001`) |
| `item_id` | BIGINT | N | **FK** | 주문 대상 품목 ID (`tb_item.id`) |
| `customer_name`| VARCHAR(100) | N | **IDX** | 발주 고객사 명 |
| `order_qty` | DECIMAL(12,2) | N | - | 수주 수량 |
| `order_date` | DATE | N | **IDX** | 수주 접수일 |
| `due_date` | DATE | N | **IDX** | 납기 예정일 |
| `order_status` | VARCHAR(30) | N | **IDX** | 진행 상태 코드 |
| `urgency_level` | INT | N | - | 긴급도 (1: 보통, 2: 긴급, 3: 최우선) |

---

### 3.3 라우팅 상세 (`tb_routing_step`)
* **설명**: 특정 품목을 제조하기 위한 표준 공정 순서와 설비, 표준공수(Tact Time)를 정의.

| 컬럼명 | 물리 타입 | NULL 허용 | Key | 한글 설명 및 제약조건 |
| :--- | :--- | :---: | :---: | :--- |
| `id` | BIGINT | N | **PK** | 단계 고유 ID |
| `routing_id` | BIGINT | N | **FK** | 라우팅 마스터 ID |
| `step_seq` | INT | N | - | 공정 순번 (10, 20, 30...) |
| `process_id` | BIGINT | N | **FK** | 표준 공정 ID (`tb_process.id`) |
| `machine_id` | BIGINT | Y | **FK** | 지정 가공 설비 ID (`tb_machine.id`) |
| `tact_time_min`| INT | N | - | 1단위 생산당 표준공수(소요 분) |

---

### 3.4 현장단말기(POP) 작업 실적 (`tb_work_execution`)
* **설명**: 현장 터치패드 단말기에서 실시간으로 수집되는 작업 시작/종료, 양품/불량 수량 기록.

| 컬럼명 | 물리 타입 | NULL 허용 | Key | 한글 설명 및 제약조건 |
| :--- | :--- | :---: | :---: | :--- |
| `id` | BIGINT | N | **PK** | 실적 고유 ID |
| `work_order_id`| BIGINT | N | **FK, IDX**| 작업지시 ID (`tb_work_order.id`) |
| `worker_id` | VARCHAR(50) | N | - | 작업자 사번/ID |
| `start_at` | DATETIME | N | **IDX** | 공정 착공 시각 |
| `end_at` | DATETIME | Y | - | 공정 완료 시각 (진행 중일 경우 NULL) |
| `good_qty` | DECIMAL(12,2) | N | - | 양품 생산 수량 (Default: 0.00) |
| `defect_qty` | DECIMAL(12,2) | N | - | 불량 발생 수량 (Default: 0.00) |
| `defect_code` | VARCHAR(30) | Y | - | 불량 원인 코드 (치수불량, 스크래치, 조립불량 등) |
| `status` | VARCHAR(20) | N | - | `RUNNING`(가동), `PAUSED`(정지), `DONE`(완료) |

---

### 3.5 일시정지 및 비가동 로그 (`tb_downtime_log`)
* **설명**: 작업 중 비가동(설비 고장, 자재 지연, 정전, 식사 등) 발생 시 정확한 비가동 시간과 원인을 추적.

| 컬럼명 | 물리 타입 | NULL 허용 | Key | 한글 설명 및 제약조건 |
| :--- | :--- | :---: | :---: | :--- |
| `id` | BIGINT | N | **PK** | 비가동 로그 ID |
| `execution_id` | BIGINT | N | **FK** | 관련 실적 ID (`tb_work_execution.id`) |
| `pause_reason` | VARCHAR(50) | N | - | 사유 코드 (`MACHINE_BREAK`, `MATERIAL_WAIT`, `REST` 등) |
| `paused_at` | DATETIME | N | - | 일시정지 시작 시각 |
| `resumed_at` | DATETIME | Y | - | 작업 재개 시각 |
| `duration_sec` | INT | Y | - | 총 비가동 초(seconds) - 재개 시 자동 연산 |

---

### 3.6 재고 원장 (`tb_inventory`) & 출하 (`tb_shipment`)
* **설명**: 최종 공정 완료 시 실시간 입고 및 출하 시 즉시 차감, 출하 취소 시 트랜잭션 롤백을 보장하는 재고 테이블.

| 테이블 | 주요 컬럼 | 비즈니스 무결성 규칙 |
| :--- | :--- | :--- |
| **`tb_inventory`** | `item_id`, `warehouse_code`, `stock_qty`, `safety_qty` | `(item_id, warehouse_code)` 복합 Unique. `stock_qty >= 0` 제약조건(CHECK) |
| **`tb_shipment`** | `shipment_no`, `order_id`, `ship_qty`, `shipped_at`, `status` | 출하 시 `stock_qty = stock_qty - ship_qty` 트랜잭션 차감. 취소 시 원상복구. |

---

## 4. 표준 DDL 생성 스크립트 (MySQL / MariaDB 호환)

```sql
-- 1. 품목 마스터
CREATE TABLE tb_item (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    item_code VARCHAR(50) NOT NULL UNIQUE,
    item_name VARCHAR(150) NOT NULL,
    item_type VARCHAR(30) NOT NULL COMMENT 'PRODUCT, SEMI, RAW',
    spec VARCHAR(255) DEFAULT NULL,
    unit VARCHAR(20) NOT NULL DEFAULT 'EA',
    safety_stock DECIMAL(12,2) NOT NULL DEFAULT 0.00,
    unit_cost DECIMAL(15,2) NOT NULL DEFAULT 0.00,
    remark VARCHAR(500) DEFAULT '',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_item_type (item_type)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 2. BOM
CREATE TABLE tb_bom (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    parent_item_id BIGINT NOT NULL,
    child_item_id BIGINT NOT NULL,
    required_qty DECIMAL(12,4) NOT NULL DEFAULT 1.0000,
    bom_rev INT NOT NULL DEFAULT 1,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (parent_item_id) REFERENCES tb_item(id),
    FOREIGN KEY (child_item_id) REFERENCES tb_item(id),
    UNIQUE KEY uk_bom_parent_child_rev (parent_item_id, child_item_id, bom_rev)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 3. 표준 공정
CREATE TABLE tb_process (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    process_code VARCHAR(50) NOT NULL UNIQUE,
    process_name VARCHAR(100) NOT NULL,
    process_type VARCHAR(30) NOT NULL COMMENT 'MACHINING, ASSEMBLY, INSPECTION',
    description VARCHAR(255) DEFAULT ''
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 4. 설비/작업장
CREATE TABLE tb_machine (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    machine_code VARCHAR(50) NOT NULL UNIQUE,
    machine_name VARCHAR(100) NOT NULL,
    daily_capacity_min INT NOT NULL DEFAULT 480 COMMENT '1일 가동가능시간(분)',
    is_active BOOLEAN NOT NULL DEFAULT TRUE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 5. 라우팅 헤더 & 상세
CREATE TABLE tb_routing (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    item_id BIGINT NOT NULL,
    routing_name VARCHAR(100) NOT NULL,
    routing_rev INT NOT NULL DEFAULT 1,
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    FOREIGN KEY (item_id) REFERENCES tb_item(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE tb_routing_step (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    routing_id BIGINT NOT NULL,
    step_seq INT NOT NULL,
    process_id BIGINT NOT NULL,
    machine_id BIGINT DEFAULT NULL,
    tact_time_min INT NOT NULL DEFAULT 10,
    FOREIGN KEY (routing_id) REFERENCES tb_routing(id),
    FOREIGN KEY (process_id) REFERENCES tb_process(id),
    FOREIGN KEY (machine_id) REFERENCES tb_machine(id),
    UNIQUE KEY uk_routing_seq (routing_id, step_seq)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 6. 수주
CREATE TABLE tb_order (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    order_no VARCHAR(50) NOT NULL UNIQUE,
    item_id BIGINT NOT NULL,
    customer_name VARCHAR(100) NOT NULL,
    order_qty DECIMAL(12,2) NOT NULL,
    order_date DATE NOT NULL,
    due_date DATE NOT NULL,
    order_status VARCHAR(30) NOT NULL DEFAULT 'RECEIVED',
    urgency_level INT NOT NULL DEFAULT 1,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (item_id) REFERENCES tb_item(id),
    INDEX idx_order_status_date (order_status, due_date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 7. 작업지시
CREATE TABLE tb_work_order (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    work_order_no VARCHAR(50) NOT NULL UNIQUE,
    order_id BIGINT NOT NULL,
    routing_step_id BIGINT NOT NULL,
    plan_qty DECIMAL(12,2) NOT NULL,
    wo_status VARCHAR(30) NOT NULL DEFAULT 'READY',
    scheduled_start DATETIME DEFAULT NULL,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (order_id) REFERENCES tb_order(id),
    FOREIGN KEY (routing_step_id) REFERENCES tb_routing_step(id),
    INDEX idx_wo_status (wo_status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 8. 현장 실적
CREATE TABLE tb_work_execution (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    work_order_id BIGINT NOT NULL,
    worker_id VARCHAR(50) NOT NULL,
    start_at DATETIME NOT NULL,
    end_at DATETIME DEFAULT NULL,
    good_qty DECIMAL(12,2) NOT NULL DEFAULT 0.00,
    defect_qty DECIMAL(12,2) NOT NULL DEFAULT 0.00,
    defect_code VARCHAR(30) DEFAULT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'RUNNING',
    FOREIGN KEY (work_order_id) REFERENCES tb_work_order(id),
    INDEX idx_work_order_status (work_order_id, status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 9. 일시정지 로그
CREATE TABLE tb_downtime_log (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    execution_id BIGINT NOT NULL,
    pause_reason VARCHAR(50) NOT NULL,
    paused_at DATETIME NOT NULL,
    resumed_at DATETIME DEFAULT NULL,
    duration_sec INT DEFAULT 0,
    FOREIGN KEY (execution_id) REFERENCES tb_work_execution(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 10. 재고 원장
CREATE TABLE tb_inventory (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    item_id BIGINT NOT NULL,
    warehouse_code VARCHAR(50) NOT NULL DEFAULT 'WH-MAIN',
    current_qty DECIMAL(12,2) NOT NULL DEFAULT 0.00,
    safety_stock DECIMAL(12,2) NOT NULL DEFAULT 0.00,
    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (item_id) REFERENCES tb_item(id),
    UNIQUE KEY uk_item_warehouse (item_id, warehouse_code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 11. 출하
CREATE TABLE tb_shipment (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    shipment_no VARCHAR(50) NOT NULL UNIQUE,
    order_id BIGINT NOT NULL,
    item_id BIGINT NOT NULL,
    ship_qty DECIMAL(12,2) NOT NULL,
    shipped_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    ship_status VARCHAR(30) NOT NULL DEFAULT 'COMPLETED',
    FOREIGN KEY (order_id) REFERENCES tb_order(id),
    FOREIGN KEY (item_id) REFERENCES tb_item(id),
    INDEX idx_shipment_date (shipped_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
```
