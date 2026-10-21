# [시스템 아키텍처 & 개발 로드맵] Spring Boot 3 + React 기반 스마트 MES

---

## 1. 아키텍처 구조도 (System Architecture)

```mermaid
flowchart TB
    subgraph ClientLayer ["Frontend (Client SPA)"]
        UI1["생산관리 웹 (PC 브라우저)"]
        UI2["현장단말기 POP 터치패드"]
        Vite["Vite + React 18/19"]
        State["State Management & API Client<br/>(Axios / TanStack Query)"]
        UI1 & UI2 --> Vite --> State
    end

    subgraph APILayer ["Backend API (Spring Boot 3.x / Java 21)"]
        Gateway["REST Controller Layer<br/>(CORS, Swagger/OpenAPI)"]
        Service["Service Layer<br/>(@Transactional 비즈니스 로직)"]
        Domain["JPA Domain / Entity Layer"]
        Gateway --> Service --> Domain
    end

    subgraph DataLayer ["Data & Persistence Layer"]
        MySQL[("MySQL 8.0 / MariaDB")]
        Redis[("Redis - 실시간 세션/캐시 (선택)")]
        Domain --> MySQL
    end

    State <-->|HTTP / REST JSON| Gateway
```

---

## 2. 레거시 대비 핵심 기술적 개선점 (Technical Improvements)

| 구분 | 기존 레거시 (Node.js Express + EJS) | 신규 전환 (Spring Boot 3 + React) | 포트폴리오 어필 포인트 |
| :--- | :--- | :--- | :--- |
| **구조** | 모놀리식 SSR (화면 + 컨트롤러 강결합) | **RESTful API + SPA 완전 분리** | 관심사의 분리(SoC), 모바일/POP 다중 클라이언트 확장성 |
| **트랜잭션** | 수동 Connection 및 에러 처리 미흡 | **Spring `@Transactional` 선언적 트랜잭션** | 출하 취소 시 재고 자동 롤백 및 동시성 무결성 보장 |
| **쿼리 성능** | Rev별 반복 쿼리(N+1), UNION ALL 병목 | **JPA Fetch Join 및 최적화된 인덱스 설계** | 실무 튜닝 경험을 바탕으로 대용량 데이터 조회 지연 해결 |
| **화면 반응성** | 페이지 전환마다 전체 HTML 재로딩 | **React 기반 모듈식 컴포넌트 & 부분 렌더링** | 현장 작업자가 터치패드에서 끊김 없이 쓰는 빠른 반응속도 |

---

## 3. 프론트엔드 (React) 시작 가이드 (안티그래비티 환경)

안티그래비티는 Node.js와 터미널 환경이 내장되어 있으므로, 별도의 프로그램을 설치할 필요 없이 바로 시작할 수 있습니다.

### 1단계: Vite React 프로젝트 생성
터미널에서 아래 명령어를 실행하여 프론트엔드 프로젝트를 초기화합니다:
```bash
# sky_mes 폴더와 나란히 두거나, 신규 포트폴리오 폴더 내에서 실행
npm create vite@latest mes-frontend -- --template react
```

### 2단계: 의존성 설치 및 실행
```bash
cd mes-frontend
npm install
npm install axios lucide-react # HTTP 통신 및 아이콘 라이브러리
npm run dev
```
* `npm run dev`를 실행하면 안티그래비티 내 브라우저에서 바로 실시간 렌더링 화면을 확인하며 작업할 수 있습니다.

---

## 4. 백엔드 (Spring Boot) 시작 가이드 (IntelliJ)

### 1단계: Spring Initializr 설정
IntelliJ에서 **New Project → Spring Initializr** 선택 후 아래와 같이 설정합니다:
* **Name**: `mes-backend`
* **Language**: Java
* **Type**: Gradle - Groovy 또는 Maven
* **JDK / Java Version**: **Java 21**
* **Spring Boot Version**: 3.2.x 이상

### 2단계: 핵심 Dependencies (의존성) 선택
1. **Spring Web**: RESTful API 엔드포인트 구현
2. **Spring Data JPA**: 객체-관계 매핑(ORM) 및 데이터 접근
3. **MySQL Driver**: MySQL 데이터베이스 연동
4. **Lombok**: Getter/Setter/Builder 보일러플레이트 코드 제거
5. **Validation**: 요청 데이터 유효성 검증 (`@NotNull`, `@Min` 등)

---

## 5. 단계별 개발 로드맵

```mermaid
gantt
    title 스마트 MES 개발 로드맵
    dateFormat  YYYY-MM-DD
    section 1단계: 설계 & 문서화
    기능정의서 및 DB설계 완료       :done,    des1, 2026-10-21, 1d
    section 2단계: 백엔드 코어
    JPA Entity & Repository 구성    :active,  be1, 2026-10-22, 2d
    기준정보 & 수주 REST API 개발   :         be2, after be1, 3d
    현장 POP 실적 & 재고 차감 로직  :         be3, after be2, 3d
    section 3단계: 프론트엔드 UI
    Vite + React 프로젝트 세팅      :         fe1, after be1, 1d
    기준정보/수주 등록 대시보드 UI  :         fe2, after fe1, 3d
    현장단말기(POP) 터치 UI 구현    :         fe3, after be3, 3d
    section 4단계: 테스트 및 포트폴리오
    API 연동 및 통합 테스트         :         qa1, after fe3, 2d
    GitHub 포트폴리오 README 작성   :         qa2, after qa1, 1d
```
