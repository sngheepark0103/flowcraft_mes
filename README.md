# FlowCraft: Enterprise Smart MES Platform

> **레거시 제조 시스템(Node.js/EJS)의 동시성·보안·조회 성능 한계를 분석하고, Spring Boot 3 + React SPA로 재설계한 스마트 제조실행시스템(MES)**

![Spring Boot 3](https://img.shields.io/badge/Spring_Boot-3.2.5-6DB33F?style=for-the-badge&logo=springboot&logoColor=white)
![Java 21](https://img.shields.io/badge/Java-21_LTS-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)
![Spring Security](https://img.shields.io/badge/Spring_Security-6-6DB33F?style=for-the-badge&logo=springsecurity&logoColor=white)
![JUnit 5](https://img.shields.io/badge/JUnit_5-MockMvc_26_Tests-25A162?style=for-the-badge&logo=junit5&logoColor=white)
![React](https://img.shields.io/badge/React-19-61DAFB?style=for-the-badge&logo=react&logoColor=black)
![Vite](https://img.shields.io/badge/Vite-8-646CFF?style=for-the-badge&logo=vite&logoColor=white)
![Zustand](https://img.shields.io/badge/Zustand-5-433E38?style=for-the-badge&logo=react&logoColor=white)
![MySQL](https://img.shields.io/badge/MySQL-8.0+-4479A1?style=for-the-badge&logo=mysql&logoColor=white)

---

## 1. 프로젝트 개요 & 레거시 현대화 (As-Is → To-Be)

정밀 기계가공·부품 조립 제조 현장을 타겟으로, 기존 모놀리식 레거시 MES에서 발생하던 **재고 오차·보안 취약점·쿼리 병목**을 대기업 엔터프라이즈 기준으로 해결했습니다.

| 핵심 영역 | 기존 레거시 한계 (As-Is) | FlowCraft MES 현대화 설계 (To-Be) | 검증 결과 |
| :--- | :--- | :--- | :--- |
| **인증·보안** | `localStorage` 토큰 노출(XSS 위험), CSRF·RBAC 부재 | **`HttpOnly` JWT 쿠키** + **SPA Double-Submit CSRF** + `/auth/me` 무중단 세션 복원 + `@PreAuthorize` RBAC | Postman QA 15건 PASS + 통합 테스트 **15건 자동화** |
| **재고 정합성·동시성** | 동시 출고 시 락·음수 방어 부재 → 갱신 손실(Lost Update) | DDD 도메인 가드(`deductStock`) + JPA **`@Version` 낙관적 락**(`409 Conflict`) + **불변 수불 원장(`tb_inventory_history`)** | 통합 테스트 **11건 자동화 (11/11 PASS)** |
| **성능·계층 구조** | 컨트롤러-DB 강결합, 연관 조회 반복(N+1) | `Controller → Service → Repository` 분리 + **`JOIN FETCH` / `countQuery` 분리** + 불변 DTO(`DTO.from()`) + 페이징 `MAX_PAGE_SIZE(100)` 캡핑 | 지연 로딩 예외 및 대량 조회 OOM 방어 |
| **QA 검증 체계** | 수동 확인 의존 → 회귀 버그 탐지 불가 | `BaseIntegrationTest`(`@Transactional` 자동 롤백 + Fast-Track 인메모리 JWT 발급) 기반 E2E 자동화 | **총 26개 통합 시나리오 자동화** |

---

## 2. 시스템 아키텍처 (System Architecture)

```mermaid
flowchart LR
    subgraph FE ["Frontend SPA (React 19 + Zustand 5)"]
        UI["대시보드 / POP 화면"] --> Store["useUserStore (인메모리 상태)"]
        Store --> Axios["apiClient (withCredentials + XSRF-TOKEN 헤더)"]
    end

    subgraph SEC ["Spring Security 6 (STATELESS)"]
        CSRF["SpaCsrfTokenRequestHandler"] --> JWT["JwtAuthenticationFilter"] --> RBAC["@PreAuthorize RBAC"]
    end

    subgraph BE ["Backend Core (Spring Boot 3.2.5 / Java 21)"]
        Ctrl["REST Controller (@Valid / 페이징 캡핑)"] --> Svc["Service (@Transactional)"]
        Svc --> Domain["Inventory (@Version) + 불변 InventoryHistory"]
        Svc --> Repo["Repository (JOIN FETCH + countQuery)"]
    end

    DB[("MySQL 8.0+ (prod) / H2 (dev)")]

    Axios <-->|"JSON + HttpOnly Cookie + X-XSRF-TOKEN"| CSRF
    RBAC --> Ctrl
    Repo --> DB
```

---

## 3. 핵심 아키텍처 의사결정 (ADR: Why & Trade-off)

1. **인증: 왜 `localStorage Bearer` 대신 `HttpOnly` 쿠키 + SPA CSRF인가?**
   * `localStorage`는 XSS 발생 시 토큰이 즉시 탈취되고, 순수 메모리 Access Token + Refresh Token 구조는 새로고침마다 재발급 지연과 토큰 저장소 관리 비용이 발생합니다.
   * 응답 바디에서 JWT를 배제하고 **`HttpOnly; SameSite=Lax` 쿠키**로만 발급한 뒤, 앱 초기화 시 `GET /api/v1/auth/me`로 인메모리 프로필만 복원했습니다. 쿠키 인증의 CSRF 위험은 로그인(`POST /auth/login`)까지 포함한 **SPA 이중 제출 쿠키(`X-XSRF-TOKEN`)**로 방어했습니다.
2. **동시성·감사: 왜 비관적 락 대신 `@Version` 낙관적 락 + 불변 수불 원장인가?**
   * 조회 비중이 압도적으로 높은 MES 재고 특성상, 비관적 락(`SELECT FOR UPDATE`)은 커넥션 풀 병목을 유발합니다. 대신 **`@Version` 낙관적 락**으로 충돌을 감지해 `409 Conflict`로 안전하게 롤백하도록 설계했습니다.
   * 모든 입·출고·실사 조정은 단일 `@Transactional` 내에서 변경 전·후 잔고(`beforeQty`, `afterQty`)와 `SecurityContext` 기반 작업자 사번(`workerId`)을 **INSERT-Only 원장(`tb_inventory_history`)**에 원자적으로 기록하며, 모든 응답은 `DTO.from()`으로 변환해 엔티티 노출을 차단했습니다.
3. **테스트 인프라: 왜 `BaseIntegrationTest`에 Fast-Track 인메모리 인증을 분리했는가?**
   * 매 테스트마다 `GET /csrf → POST /login` HTTP 왕복과 BCrypt 연산을 반복하면 전체 스위트 속도가 급격히 느려집니다.
   * 인증 자체를 검증할 때는 실제 HTTP 로그인(`loginAsAdminHttp()`)을, 재고 등 타 도메인 테스트에서는 `JwtProvider`로 즉시 쿠키를 발급하는 **`createAdminAuthCookie()` / `createWorkerAuthCookie()`**를 분리 적용하고, `@Transactional` 자동 롤백으로 테스트 간 데이터 격리를 보장했습니다.

---

## 4. 트러블슈팅 & 엔지니어링 개선 사례

| 이슈 | 원인 분석 (Root Cause) | 해결 및 검증 (Solution) |
| :--- | :--- | :--- |
| **SPA CSRF `403` 거부** | Spring Security 6 `SpaCsrfTokenRequestHandler`는 쿠키 원본 값과 마스킹 토큰을 구분 검증하며, `CsrfController`는 보안을 위해 바디가 아닌 `Set-Cookie: XSRF-TOKEN`으로만 토큰을 전달 | 프론트 `apiClient.js`에서 `document.cookie`의 `XSRF-TOKEN` 원본 값을 추출해 `X-XSRF-TOKEN` 헤더로 주입하도록 통일, 로그인·로그아웃·수불 전 구간 검증 통과 |
| **수불 이력 `JOIN FETCH` 페이징 최적화** | `Page<InventoryHistory>` 조회 시 연관 엔티티(`inventory`, `item`) N+1을 막기 위해 `JOIN FETCH`를 쓰면 Hibernate의 자동 카운트 쿼리 생성과 충돌 발생 | 데이터 조회 쿼리(`JOIN FETCH h.inventory inv JOIN FETCH inv.item i`)와 페이징용 `countQuery`를 명시적으로 분리하여 단일 조인 조회와 페이징 정합성을 동시에 달성 |
| **JWT 보안 검증 3축 정밀화** | 서명 위변조 테스트(`AUTH-012`)에 비정상 문자열을 사용하면 서명 검증 단계 전에 파싱 오류(`Malformed`)로 차단되어 만료/서명 위변조 검증이 누락되는 맹점 발견 | ① 정상 토큰의 Signature만 변조해 **서명 위변조(`AUTH-012`)** 분리 ② `@Value("${jwt.secret}")` 기반 과거 만료 토큰(`createExpiredAuthCookie()`)으로 **만료 차단(`AUTH-013`)** 분리 ③ `Bearer undefined` 헤더 시 **쿠키 폴백(`AUTH-014`)**까지 전수 자동화 |

---

## 5. 구현 현황 & QA 자동화 테스트 (`26 Integration Tests`)

| 도메인 | 구현 범위 | 자동화 테스트 | 상태 |
| :--- | :--- | :--- | :---: |
| **인증·보안 (`user` / `security`)** | `HttpOnly` JWT, SPA CSRF, `/auth/me` 세션 복원, `/auth/logout`, RBAC, React `AuthGuard` | `AuthenticationIntegrationTest` (**15건**, AUTH-001~018) | ✅ 완료 |
| **재고 원장 (`inventory`)** | 조회(목록/단건), 입고(`INBOUND`), 출고(`ISSUED`), 실사 조정(`ADJUSTMENT_IN/OUT`), 감사 이력 페이징, `@Version` 낙관적 락 | `InventoryIntegrationTest` (**11건**, INV-001~011) | ✅ 완료 |
| **기준정보·수주·POP (`item`, `order`, `pop`, `workorder`)** | 3정규형 엔티티·Repository·기본 API, `DataInitializer` 시드 데이터, 프론트 대시보드 레이아웃 | API 실연동 고도화 중 | 🔄 진행 중 |
| **LOT 추적성 (`Phase 2`)** | LOT 마스터·LOT별 재고 원장, FIFO 불출 추천, 원자재↔완제품 정·역방향 계보 추적(Genealogy) | 설계 완료 후 구현 예정 | 🚧 예정 |

<details>
<summary><strong>자동화 테스트 26건 상세 시나리오 펼쳐보기 (Authentication 15건 + Inventory 11건)</strong></summary>

* **`AuthenticationIntegrationTest` (15건)**
  * CSRF: 비로그인 발급(`AUTH-001`), CSRF 누락 로그인 403(`AUTH-008`), 위조 CSRF 403(`AUTH-009`), 인증 세션 CSRF 누락 POST 403(`AUTH-015`)
  * 로그인·검증: 정상 로그인 + `HttpOnly`/`Path=/` + 본문 토큰 미노출(`AUTH-002~004`), 비밀번호 오류 401(`AUTH-005`), 미존재 사번 401 계정 열거 방지(`AUTH-006`), 필수값 누락 400(`AUTH-007`)
  * 토큰·세션·RBAC: `/auth/me` 세션 복원(`AUTH-010`), 미인증 401(`AUTH-011`), 서명 위변조 401(`AUTH-012`), 만료 토큰 401(`AUTH-013`), `Bearer undefined` 쿠키 폴백 200(`AUTH-014`), 로그아웃 `Max-Age=0` 및 재접근 차단(`AUTH-016~017`), 작업자의 관리자 API 호출 403(`AUTH-018`)
* **`InventoryIntegrationTest` (11건)**
  * 정상 트랜잭션: 전체 목록·단건 DTO 조회(`INV-001~002`), 입고(`INV-003`), 출고(`INV-004`), 실사 조정(`INV-005`), 감사 이력 페이징 조회(`INV-006`)
  * 방어·동시성: 가용 재고 초과 출고 409 차단(`INV-007`), 음수 수량 400 차단(`INV-008`), 미존재 ID 404(`INV-009`), 작업자 입고 403 차단(`INV-010`), `@Version` 낙관적 락 충돌(`ObjectOptimisticLockingFailureException`) 검증(`INV-011`)

</details>

---

## 6. 주요 증빙 스크린샷 (Screenshots)

### 1) React 로그인 & CSRF·인증 API 네트워크 검증 (`csrf → login → logout 200 OK`)
![로그인 및 CSRF 네트워크 검증](docs/images/01-login-csrf-network.png)

### 2) JUnit 5 + MockMvc 통합 테스트 전수 통과 (`100% successful`)
![통합 테스트 전수 통과](docs/images/04-inventory-integration-test-pass.png)

<details>
<summary><strong>추가 증빙 스크린샷 3건 펼쳐보기 (HttpOnly 쿠키 속성 · 대시보드 UI · H2 DB VERSION 컬럼)</strong></summary>

#### 3) 브라우저 `HttpOnly` JWT 쿠키 & `XSRF-TOKEN` 보안 속성 확인
![HttpOnly 쿠키 및 XSRF-TOKEN 검증](docs/images/02-httponly-cookie-security.jpg)

#### 4) 관리자 대시보드 레이아웃 및 RBAC 네비게이션 UI *(API 실연동 고도화 중)*
![관리자 대시보드 UI](docs/images/03-dashboard-ui-preview.jpg)

#### 5) H2 웹 콘솔 DB 테이블 및 낙관적 락(`VERSION`) 컬럼 검증
![H2 콘솔 테이블 및 VERSION 컬럼 확인](docs/images/05-h2-console-inventory.png)

</details>

---

## 7. 설계 산출물 & 빠른 실행 가이드 (Specs & Quick Start)

### 📚 상세 엔지니어링 문서
* [01. 기능 정의서](docs/01_REQUIREMENTS_SPEC.md) · [02. DB 설계서 & ERD](docs/02_DATABASE_SPEC.md) · [03. 시스템 아키텍처](docs/03_SYSTEM_ARCHITECTURE.md) · [04. 백엔드 API 명세서](docs/04_BACKEND_API_SPEC.md) · [05. 프론트엔드 설계서](docs/05_FRONTEND_DESIGN_SPEC.md)
* QA 테스트 명세서: [인증 API QA (18건)](docs/testing/authentication-test-cases.md) · [재고 API QA (11건)](docs/testing/inventory-test-cases.md)

### ⚡ 로컬 실행 및 테스트 (`dev` 프로필 — 별도 DB 설치 불필요, H2 인메모리 + 시드 자동 로딩)
```bash
# 1. 백엔드 통합 테스트 전체 실행 (JUnit 5 + MockMvc)
cd mes-backend && ./gradlew test

# 2. 백엔드 API 서버 기동 (http://localhost:8080, H2 콘솔: /h2-console)
cd mes-backend && ./gradlew bootRun

# 3. 프론트엔드 개발 서버 기동 (http://localhost:5173)
cd mes-frontend && npm install && npm run dev
```

> **`dev` 테스트 계정**: 관리자 `EMP-9612` (`ROLE_ADMIN`, `PLANT-ULSAN`) / 현장 작업자 `EMP-1001` (`ROLE_WORKER`, `PLANT-CHANGWON`) — 공통 비밀번호 `1234`

---

## 8. 디렉토리 구조 & Phase 2 로드맵

```text
flowcraft-mes
 ├── docs/          # 설계 명세서 5종, QA 테스트 케이스, 증빙 스크린샷
 ├── mes-backend/   # Spring Boot 3.2.5 (Java 21) REST API & 통합 테스트 (26 Tests)
 └── mes-frontend/  # React 19 + Vite 8 + Zustand 5 SPA 클라이언트
```

* **Phase 2 로드맵**: ① **LOT 전후방 추적성(Genealogy) & FIFO 불출 추천** 구현 ② 대시보드·재고·수주·POP 프론트엔드 API 실연동 ③ **OPC UA Edge Gateway** 기반 설비 가동 신호 실시간 수집 연동
