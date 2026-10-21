# [프론트엔드 설계서] React 18 + Vite UI 아키텍처 & 컴포넌트 설계

---

## 1. 기술 스택 및 라이브러리 (Tech Stack)

* **Build Tool**: Vite 5.x (초고속 HMR 및 경량 번들링)
* **Framework**: React 18/19 (Functional Components + Hooks)
* **Routing**: React Router DOM v6
* **HTTP Client**: Axios (인터셉터 기반 전역 에러 핸들링 및 토큰 관리)
* **Styling**: Tailwind CSS (유틸리티 퍼스트 반응형 스타일링)
* **Icons**: Lucide React (가볍고 일관된 모던 SVG 아이콘)

---

## 2. 프론트엔드 프로젝트 폴더 아키텍처

도메인 기능(Feature) 단위로 응집도를 높인 구조를 채택하여 유지보수성을 극대화합니다.

```
mes-frontend/src
 ├── api/                   # Axios 설정 및 도메인별 API 호출 함수
 │    ├── client.js         # Axios 인스턴스 (Base URL, Timeout, Interceptors)
 │    ├── itemApi.js        # 품목/라우팅 API
 │    ├── orderApi.js       # 수주/지시 API
 │    ├── popApi.js         # 현장 POP 실적 API
 │    └── inventoryApi.js   # 재고/출하 API
 ├── assets/                # 이미지, 로고, 정적 리소스
 ├── components/            # 재사용 가능한 공통 UI 컴포넌트
 │    ├── common/
 │    │    ├── Button.jsx       # 표준 버튼 (Primary, Danger, Success, Outline)
 │    │    ├── Modal.jsx        # 범용 모달 팝업
 │    │    ├── Table.jsx        # 페이징 & 정렬 지원 공통 데이터 그리드
 │    │    ├── StatusBadge.jsx  # 수주/작업 상태 뱃지 (진행중, 완료, 대기 등)
 │    │    └── InputField.jsx   # 라벨/유효성검사 포함 입력 폼
 │    └── layout/
 │         ├── AdminLayout.jsx  # PC 관리자용 (사이드바 + 헤더 + 컨텐츠)
 │         ├── PopLayout.jsx    # 현장 터치패드 POP 전용 풀스크린 레이아웃
 │         ├── Sidebar.jsx      # 네비게이션 사이드바
 │         └── Header.jsx       # 사용자 정보, 알림, 현재 시각
 ├── features/              # 도메인별 전용 컴포넌트 및 페이지
 │    ├── dashboard/        # 실시간 모니터링, KPI 카드, 부하율 그래프
 │    ├── master/           # 품목/BOM/라우팅 기준정보 등록 및 조회
 │    ├── order/            # 수주 등록, 엑셀 일괄 업로드, 작업지시 발행
 │    ├── pop/              # 현장단말기 (착공/일시정지/종료 대형 터치패드)
 │    └── inventory/        # 재고 수불부, 출하 처리 모달
 ├── hooks/                 # 커스텀 훅 (useOrderList, usePopStatus 등)
 ├── routes/                # 라우팅 라우터 설정 (AppRoutes.jsx)
 ├── utils/                 # 날짜 포맷팅(dateFormatter.js), 숫자 포맷터
 ├── App.jsx
 └── main.jsx
```

---

## 3. 화면별 레이아웃 이원화 전략 (Dual-Layout Strategy)

본 시스템은 **PC 관리자 환경**과 **현장 작업자(POP) 환경**의 UX 요구사항이 완전히 다르므로 2개의 레이아웃을 분리하여 구현합니다.

```mermaid
flowchart TD
    User([사용자 접속]) --> Route{URL 경로 분기}
    
    Route -->|/dashboard, /orders, /items| AdminLayout["PC 관리자 레이아웃 (AdminLayout)<br/>- 좁은 여백, 많은 정보량<br/>- 데이터 그리드, 필터, 엑셀 업/다운로드<br/>- 좌측 사이드바 + 상단 네비게이션"]
    
    Route -->|/pop/*| PopLayout["현장단말기 레이아웃 (PopLayout)<br/>- 10~15인치 태블릿/터치스크린 최적화<br/>- 장갑 착용 작업자를 위한 대형 버튼<br/>- 실시간 상태 컬러(초록:가동, 주황:정지, 빨강:비가동)"]
```

---

## 4. 핵심 페이지 및 UI 컴포넌트 명세

### 4.1 PC 관리자 화면 (Admin Views)

1. **종합 모니터링 대시보드 (`/dashboard`)**:
   * **KPI 요약 카드**: 금일 수주량, 금일 생산 진척률(%), 가동 설비 수, 금일 불량률
   * **설비 부하율 차트**: 설비별 1일 생산능력 대비 작업지시 할당량 가시화
   * **라인별 병목 모니터링**: 지연 발생 공정 실시간 하이라이트 표시
2. **수주 및 작업지시 관리 (`/orders`)**:
   * 날짜/거래처/상태별 다중 검색 필터
   * **엑셀 수주 일괄 업로드 모달**: 드래그 앤 드롭으로 엑셀 파일 파싱 후 즉시 반영
   * **작업지시 발행 액션**: 수주 선택 후 클릭 한 번으로 공정별 작업지시서 분할 생성
3. **재고 및 출하 관리 (`/inventory`)**:
   * 실시간 가용 재고 그리드 (안전재고 미달 시 빨간색 경고 뱃지)
   * **출하 등록 모달**: 출하 수량 입력 시 가용 재고 초과 방지 실시간 밸리데이션

---

### 4.2 현장단말기(POP) 터치스크린 화면 (`/pop`)

작업자가 터치 패드 환경에서 마우스/키보드 없이 손쉽게 작업할 수 있도록 설계합니다.

```
+-----------------------------------------------------------------------+
| [LINE 1 - CNC 01호기]   작업자: 홍길동 (EMP001)       현재시각: 14:35:10 |
+-----------------------------------------------------------------------+
|  [지시번호] WO-20261021-003          [품목] SPINDLE-SHAFT-01           |
|  [목표수량] 100 EA                  [현재진척] 양품: 42 EA / 불량: 1 EA |
|  [진행상태] ● 가동 중 (RUNNING)      [가동시간] 01시간 24분 12초        |
+-----------------------------------------------------------------------+
|                                                                       |
|   +-------------------+  +-------------------+  +------------------+  |
|   |                   |  |                   |  |                  |  |
|   |    [ 작업 착공 ]    |  |    [ 일시 정지 ]    |  |   [ 작업 완료 ]   |  |
|   |      (START)      |  |      (PAUSE)      |  |    (COMPLETE)    |  |
|   |    [초록색 버튼]    |  |    [주황색 버튼]    |  |   [파란색 버튼]   |  |
|   |                   |  |                   |  |                  |  |
|   +-------------------+  +-------------------+  +------------------+  |
|                                                                       |
+-----------------------------------------------------------------------+
```

* **일시정지 팝업**: 설비 고장, 자재 대기, 식사/휴식, 품질 검사 등 4~6개의 큰 터치 버튼으로 사유 즉시 선택
* **작업완료 모달**: 터치식 숫자 키패드(Numpad)를 화면에 띄워 양품/불량 수량을 즉시 터치 입력 가능

---

## 5. API 통신 및 전역 상태 흐름 (Axios Interceptor)

```javascript
// src/api/client.js 설계 예시
import axios from 'axios';

const client = axios.create({
  baseURL: import.meta.env.VITE_API_URL || 'http://localhost:8080/api/v1',
  timeout: 5000,
  headers: {
    'Content-Type': 'application/json',
  },
});

// 응답 인터셉터: 성공 응답 자동 unwrap 및 공통 에러 핸들링
client.interceptors.response.use(
  (response) => response.data.data, // ApiResponse의 data만 바로 반환
  (error) => {
    const message = error.response?.data?.message || '서버 통신 중 오류가 발생했습니다.';
    alert(message); // 토스트 알림으로 대체 가능
    return Promise.reject(error);
  }
);

export default client;
```
