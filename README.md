# FlowCraft: Enterprise Smart MES Platform

> **엔터프라이즈 보안(HttpOnly JWT + SPA CSRF)과 데이터 정합성(낙관적 락·수불 감사 이력)을 갖춘 스마트 제조실행시스템(MES)**

![Spring Boot 3](https://img.shields.io/badge/Spring_Boot-3.2.5-6DB33F?style=for-the-badge&logo=springboot&logoColor=white)
![Java 21](https://img.shields.io/badge/Java-21_LTS-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)
![Spring Security](https://img.shields.io/badge/Spring_Security-6-6DB33F?style=for-the-badge&logo=springsecurity&logoColor=white)
![React](https://img.shields.io/badge/React-19-61DAFB?style=for-the-badge&logo=react&logoColor=black)
![Vite](https://img.shields.io/badge/Vite-8-646CFF?style=for-the-badge&logo=vite&logoColor=white)
![MySQL](https://img.shields.io/badge/MySQL-8.0+-4479A1?style=for-the-badge&logo=mysql&logoColor=white)

---

## 📖 프로젝트 소개 (Overview)

**FlowCraft**는 정밀 기계가공 및 부품 조립 제조업을 타겟으로 설계된 **엔터프라이즈 스마트 제조 실행 시스템(MES)**입니다.  
기존 Node.js(Express) + SSR(EJS) 모놀리식 레거시 구조의 한계(트랜잭션 분리 미흡, 보안 체계 부재, 조회 성능 병목)를 극복하기 위해 **Spring Boot 3 (REST API) + React (SPA)** 아키텍처로 재설계하였습니다.

---

## 🚀 구현 및 검증 완료 성과 (Implemented & Verified)

### 1. 엔터프라이즈 인증·보안 아키텍처 (`Postman QA 15건 PASS`)
* **XSS 토큰 탈취 원천 차단**: JWT를 응답 본문이나 `localStorage`에 노출하지 않고 **`HttpOnly` 쿠키(`access_token`)** 로만 발급하며, 프론트엔드는 순수 인메모리 상태(`useUserStore`)로 인증 프로필을 관리합니다.
* **SPA CSRF 이중 제출 방어 (`SpaCsrfTokenRequestHandler`)**: `GET /api/v1/auth/csrf` 선행 발급 후 로그인을 포함한 모든 상태 변경 요청에 `X-XSRF-TOKEN` 헤더 검증을 강제합니다.
* **무중단 세션 복원 & RBAC 인가**: `GET /api/v1/auth/me` 기반 세션 복원, 로그아웃 시 쿠키 즉시 만료(`Max-Age=0`), React 중첩 라우팅 `AuthGuard` 및 역할별(`ROLE_ADMIN`, `ROLE_MANAGER`, `ROLE_WORKER`) 접근 제어를 구현했습니다.

### 2. 재고(Inventory) 원장 무결성 & 동시성 제어 (`통합 테스트 11/11 PASS`)
* **DDD Rich Domain Model**: 엔티티(`Inventory`) 생성 및 입·출고 시점에 비정상/음수 수량을 원천 차단합니다.
* **낙관적 락(Optimistic Lock) 동시성 방어**: `@Version` 필드를 통해 다중 작업자의 동시 출고 시 갱신 손실(Lost Update)을 감지하고 `409 Conflict`로 안전하게 차단합니다.
* **수불 감사 이력(Audit Trail)**: 입·출고 및 실사 조정 시 단일 `@Transactional` 내에서 변경 전/후 잔고, 전표/참조번호, 서버 `SecurityContext` 기반 작업자 사번을 불변 이력(`tb_inventory_history`)으로 원자적 기록합니다.
* **N+1 방지 & DoS 방어**: `JOIN FETCH i.item` 쿼리로 연관 품목 조회 N+1 문제를 제거하고, 이력 페이징 조회 최대 건수를 100건으로 캡핑(Clamping)했습니다.

### 3. QA 자동화 테스트 (`JUnit 5 + MockMvc`)
* **`BaseIntegrationTest`**: `@Transactional` 테스트별 자동 롤백 격리, `Fast-Track` 인메모리 JWT 쿠키 프로비저닝, CSRF 이중 제출 헬퍼를 표준화했습니다.
* **`InventoryIntegrationTest`**: 조회·입고·출고·실사조정·수불이력·재고부족(`409`)·유효성(`400`)·미존재(`404`)·권한차단(`403`)·낙관적 락 충돌 검증까지 **11대 시나리오 전수 통과 (`11 tests, 0 failures`)** 를 달성했습니다.

---

## 📸 구현 및 검증 스크린샷 (Screenshots)

### 1) React 로그인 UI & CSRF/인증 API 통신 검증 (`csrf → login → logout 200 OK`)
![로그인 및 CSRF 네트워크 검증](docs/images/01-login-csrf-network.png)

### 2) 브라우저 `HttpOnly` JWT 쿠키 & `XSRF-TOKEN` 보안 속성 확인
![HttpOnly 쿠키 및 XSRF-TOKEN 검증](docs/images/02-httponly-cookie-security.jpg)

### 3) 관리자 대시보드 레이아웃 및 RBAC 네비게이션 UI *(API 실연동 고도화 진행 중)*
![관리자 대시보드 UI](docs/images/03-dashboard-ui-preview.jpg)

### 4) JUnit 5 + MockMvc 재고 도메인 통합 테스트 11건 전수 통과 (`100% successful`)
![재고 통합 테스트 11건 전수 통과](docs/images/04-inventory-integration-test-pass.png)

### 5) H2 웹 콘솔 DB 테이블 생성 및 낙관적 락(`VERSION`) 컬럼 검증
![H2 콘솔 테이블 및 VERSION 컬럼 확인](docs/images/05-h2-console-inventory.png)

---

## 📚 상세 엔지니어링 설계 & QA 문서 (Specifications)

* 📄 **[01. 기능 정의서 (Requirements Spec)](docs/01_REQUIREMENTS_SPEC.md)**: 핵심 도메인 비즈니스 룰 및 예외 처리 정책
* 🗄️ **[02. 데이터베이스 설계서 & ERD (Database Spec)](docs/02_DATABASE_SPEC.md)**: 3정규형 표준 테이블 명세서, Mermaid ERD 및 DDL
* 🏗️ **[03. 시스템 아키텍처 & ADR (Architecture)](docs/03_SYSTEM_ARCHITECTURE.md)**: 레거시 대비 개선점 및 아키텍처 의사결정
* 🔌 **[04. 백엔드 REST API 명세서 (API Spec)](docs/04_BACKEND_API_SPEC.md)**: JPA 엔티티 설계 원칙, 공통 응답 포맷, REST API 스펙
* 🎨 **[05. 프론트엔드 UI/UX 설계서 (Frontend Spec)](docs/05_FRONTEND_DESIGN_SPEC.md)**: Feature 기반 폴더 구조 및 PC/POP 이원화 레이아웃
* 🧪 **[인증 API QA 테스트 명세서](docs/testing/authentication-test-cases.md)** / **[재고 API QA 테스트 명세서](docs/testing/inventory-test-cases.md)**

---

## 🛠️ 프로젝트 디렉토리 구조 & 로드맵

```text
flowcraft-mes
 ├── docs/                  # 시스템 설계 명세서, QA 테스트 케이스 및 증빙 스크린샷
 ├── mes-backend/           # Spring Boot 3.2 (Java 21) REST API & JUnit 5 통합 테스트
 └── mes-frontend/          # React + Vite 프론트엔드 SPA 클라이언트
```

### 🚧 고도화 진행 중 (Phase 2 Roadmap)
* 프론트엔드 대시보드 · 수주 · POP 현장단말기 백엔드 API 실연동
* 공정 라우팅(Routing) 기반 **LOT 전후방 추적성(Traceability)** 구현
* **OPC UA Edge Gateway** 기반 설비 가동 신호 실시간 수집 연동
