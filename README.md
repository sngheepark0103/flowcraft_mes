# FlowCraft: Enterprise Smart MES Platform

> **수주부터 POP 현장실적, 재고 원장까지 실시간 공정 흐름을 제어하는 고성능 스마트 제조실행시스템**

![Spring Boot 3](https://img.shields.io/badge/Spring_Boot-3.2+-6DB33F?style=for-the-badge&logo=springboot&logoColor=white)
![Java 21](https://img.shields.io/badge/Java-21_LTS-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)
![React](https://img.shields.io/badge/React-18+-61DAFB?style=for-the-badge&logo=react&logoColor=black)
![Vite](https://img.shields.io/badge/Vite-5+-646CFF?style=for-the-badge&logo=vite&logoColor=white)
![MySQL](https://img.shields.io/badge/MySQL-8.0+-4479A1?style=for-the-badge&logo=mysql&logoColor=white)
![TailwindCSS](https://img.shields.io/badge/Tailwind_CSS-38B2AC?style=for-the-badge&logo=tailwind-css&logoColor=white)

---

## 📖 프로젝트 소개 (Overview)

**FlowCraft**는 정밀 기계가공 및 부품 조립 제조업을 타겟으로 한 **엔터프라이즈 스마트 제조 실행 시스템(MES)**입니다.  
기존 Node.js(Express) + SSR(EJS) 모놀리식 아키텍처의 성능 한계(N+1 쿼리 병목, 트랜잭션 부재, 화면 재로딩 지연)를 극복하기 위해, **Spring Boot 3(REST API) + React 18(SPA)** 구조로 재설계하여 **데이터 정합성(ACID)과 초 단위 현장 반응성**을 동시에 달성했습니다.

---

## 🚀 핵심 차별점 및 기술적 성과 (Highlights)

1. **현장단말기(POP) 맞춤형 이원화 UX**:
   * PC 관리자용 데이터 그리드와 현장 터치패드용 대형 버튼 UI를 완전 분리 설계하여 작업자 편의성 극대화
2. **트랜잭션 기반 무결성 보장 (`@Transactional`)**:
   * 완제품 최종 공정 완료 시 자동 입고 처리
   * 출하 시 가용 재고 실시간 차감 및 출하 취소 시 원상복구(Rollback) 트랜잭션 보장
3. **쿼리 최적화 및 N+1 문제 해결**:
   * 공정 라우팅 및 BOM 조회 시 지연 로딩(`LAZY`)과 최적화된 벌크 쿼리를 적용하여 데이터 조회 속도 대폭 개선
4. **설비 비가동 원인 추적 & 부하율 분석**:
   * 설비 고장/자재 대기/식사 등 비가동 타임스탬프 로깅 및 표준공수 기반 1일 설비 부하율 실시간 산출

---

## 📚 상세 엔지니어링 설계 문서 (Specifications)

프로젝트 기획부터 DB 모델링, API 스펙, UI 설계까지 체계적으로 정리된 산출물입니다:

* 📄 **[01. 기능 정의서 (Requirements Spec)](docs/01_REQUIREMENTS_SPEC.md)**: 5대 핵심 도메인 비즈니스 룰 및 예외 처리 정책
* 🗄️ **[02. 데이터베이스 설계서 & ERD (Database Spec)](docs/02_DATABASE_SPEC.md)**: 3정규형 11개 표준 테이블 명세서, Mermaid ERD 및 DDL
* 🏗️ **[03. 시스템 아키텍처 & ADR (Architecture)](docs/03_SYSTEM_ARCHITECTURE.md)**: 레거시 대비 개선점, 프론트/백엔드 아키텍처
* 🔌 **[04. 백엔드 REST API 명세서 (API Spec)](docs/04_BACKEND_API_SPEC.md)**: JPA 엔티티 설계 원칙, 공통 응답 포맷, 5대 도메인 REST API 스펙
* 🎨 **[05. 프론트엔드 UI/UX 설계서 (Frontend Spec)](docs/05_FRONTEND_DESIGN_SPEC.md)**: Feature 기반 폴더 구조, PC vs POP 터치스크린 이원화 레이아웃

---

## 🛠️ 프로젝트 디렉토리 구조 (Directory Structure)

```
flowcraft-mes
 ├── docs/                  # 시스템 설계 및 아키텍처 명세서
 ├── mes-backend/           # Spring Boot 3.x (Java 21) REST API 서버
 └── mes-frontend/          # Vite + React 18 프론트엔드 클라이언트
```
