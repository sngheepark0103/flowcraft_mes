# 인증(Authentication) API 테스트 케이스

## 1. 테스트 개요

| 항목 | 내용 |
|---|---|
| 대상 | HttpOnly 쿠키 기반 JWT 인증 + SPA CSRF 방어 |
| 도구 | Postman (수동 테스트) |
| 서버 | `http://localhost:8080` (Postman 환경변수: `{{baseUrl}}`) |
| 프로필 | `dev` (H2 인메모리 DB, `DataInitializer` 시드 계정 사용) |
| 테스트 일자 | YYYY-MM-DD |
| 테스터 | |

### 테스트 계정 (dev 전용)

| 사번 (Postman 환경변수) | 비밀번호 (Postman 환경변수) | 권한 | 소속 공장 |
|---|---|---|---|
| `{{testWorkerId}}` (`EMP-9612`) | `{{testPassword}}` | `ROLE_ADMIN` | `PLANT-ULSAN` |
| `EMP-1001` | `{{testPassword}}` | `ROLE_WORKER` | `PLANT-CHANGWON` |

> **참고**: GitHub 공개 저장소에 자격 증명이 노출되는 것을 방지하고 재사용성을 높이기 위해 기본 URL과 계정 정보는 Postman 환경 변수(`{{baseUrl}}`, `{{testWorkerId}}`, `{{testPassword}}`)로 표기합니다. (`dev` 프로필의 시드 비밀번호는 다른 환경과 절대 재사용하지 않습니다.)

### 판정(상태) 정의

| 판정 | 의미 |
|---|---|
| `PASS` | 예상 결과와 실제 결과가 일치 |
| `FAIL` | 예상 결과와 실제 결과가 불일치 (발견된 이슈에 원인 기록) |
| `NOT RUN` | 아직 실행하지 않음 |
| `BLOCKED` | 선행 기능 미구현 등으로 실행 불가 |

### Postman 공통 설정

#### 1) Postman 환경 변수 (Environment)

| 변수명 | 설정 값 (`dev` 기준) | 설명 |
|---|---|---|
| `{{baseUrl}}` | `http://localhost:8080` | 백엔드 API 기본 URL |
| `{{testWorkerId}}` | `EMP-9612` | 관리자(`ROLE_ADMIN`) 테스트 사번 |
| `{{testPassword}}` | *(로컬 시드 비밀번호)* | 테스트 계정 비밀번호 |

#### 2) 요청 공통 설정
- **Authorization 탭**: `No Auth` (JWT는 `access_token` 쿠키로만 전달)
- **`XSRF-TOKEN` 확보**: `GET {{baseUrl}}/api/v1/auth/csrf` 요청 후 발급된 **`XSRF-TOKEN` 쿠키의 원본 값**을 복사 (`SpaCsrfTokenRequestHandler`는 요청 헤더 값을 디코딩/검증하므로 응답 본문의 마스킹된 `token`이 아닌 **`XSRF-TOKEN` 쿠키 원본 값**을 사용해야 함)
- **변경 요청(POST/PUT/DELETE) 공통 헤더**:
  - `X-XSRF-TOKEN: {XSRF-TOKEN 쿠키의 원본 값}`
  - `Content-Type: application/json`

---

## 2. 테스트 케이스 요약

| TC ID | 분류 | 테스트 케이스명 | API | 예상 상태 코드 | 판정 | 비고 |
|---|---|---|---|---|---|---|
| [AUTH-001](#auth-001--비로그인-상태에서-csrf-토큰-발급) | CSRF 발급 | 비로그인 상태에서 CSRF 토큰 발급 | `GET /api/v1/auth/csrf` | 200 | PASS | |
| [AUTH-002](#auth-002--정상-로그인-및-jwt-쿠키-발급) | 로그인 | 정상 로그인 및 JWT 쿠키 발급 | `POST /api/v1/auth/login` | 200 | PASS | |
| [AUTH-003](#auth-003--응답-본문-jwt-미노출-확인-xss-방어) | 로그인 | 응답 본문 JWT 미노출 확인 (XSS 방어) | `POST /api/v1/auth/login` | 200 | PASS | |
| [AUTH-004](#auth-004--access_token-쿠키-보안-속성-검증) | 로그인 | `access_token` 쿠키 보안 속성 검증 | `POST /api/v1/auth/login` | 200 | PASS | dev 환경 기준 (`Max-Age=86400`, `Secure=false`) |
| [AUTH-005](#auth-005--비밀번호-불일치-시-로그인-거부) | 로그인 | 비밀번호 불일치 시 로그인 거부 | `POST /api/v1/auth/login` | 401 | PASS | |
| [AUTH-006](#auth-006--존재하지-않는-사번-로그인-거부-및-계정-열거-방지) | 로그인 | 존재하지 않는 사번 로그인 거부 및 계정 열거 방지 | `POST /api/v1/auth/login` | 401 | PASS | AUTH-005와 동일 메시지 |
| [AUTH-007](#auth-007--필수값-누락-시-입력값-검증-동작-확인) | 로그인 | 필수값 누락 시 입력값 검증 동작 확인 | `POST /api/v1/auth/login` | 400 | PASS | `@NotBlank` 검증 |
| [AUTH-008](#auth-008--csrf-토큰-누락-시-로그인-차단-login-csrf-방어) | 로그인 | CSRF 토큰 누락 시 로그인 차단 (Login CSRF 방어) | `POST /api/v1/auth/login` | 403 | PASS | |
| [AUTH-009](#auth-009--위조된-csrf-토큰으로-로그인-시도-시-차단) | 로그인 | 위조된 CSRF 토큰으로 로그인 시도 시 차단 | `POST /api/v1/auth/login` | 403 | PASS | |
| [AUTH-010](#auth-010--유효한-jwt-쿠키로-보호된-api-정상-접근) | 보호된 API | 유효한 JWT 쿠키로 보호된 API 정상 접근 | `GET /api/v1/items` | 200 | PASS | |
| [AUTH-011](#auth-011--jwt-없이-보호된-api-품목-조회-접근-차단) | 보호된 API | JWT 없이 보호된 API(품목 조회) 접근 차단 | `GET /api/v1/items` | 401 | PASS | |
| [AUTH-012](#auth-012--위조변조된-jwt-쿠키로-접근-시-차단) | 보호된 API | 위조/변조된 JWT 쿠키로 접근 시 차단 | `GET /api/v1/items` | 401 | PASS | 서명 불일치 |
| [AUTH-013](#auth-013--만료된-jwt-쿠키로-접근-시-차단) | 보호된 API | 만료된 JWT 쿠키로 접근 시 차단 | `GET /api/v1/items` | 401 | PASS | 테스트 후 설정 원복 |
| [AUTH-014](#auth-014--bearer-undefined-헤더-포함-시-쿠키-폴백-인증) | 보호된 API | `Bearer undefined` 헤더 포함 시 쿠키 폴백 인증 | `GET /api/v1/items` | 200 | PASS | 프론트 레거시 호환 |
| [AUTH-015](#auth-015--로그인-상태에서-csrf-토큰-없는-상태-변경-요청-차단) | 보호된 API | 로그인 상태에서 CSRF 토큰 없는 상태 변경 요청 차단 | `POST /api/v1/pop/start` | 403 | PASS | |
| [AUTH-016](#auth-016--로그아웃-시-access_token-쿠키-만료-처리) | 미구현 기능 | 로그아웃 시 `access_token` 쿠키 만료 처리 | `POST /api/v1/auth/logout` | 200 | BLOCKED | 로그아웃 API 미구현 |
| [AUTH-017](#auth-017--로그아웃-후-보호된-api-재접근-차단) | 미구현 기능 | 로그아웃 후 보호된 API 재접근 차단 | `GET /api/v1/items` | 401 | BLOCKED | 로그아웃 API 미구현 |
| [AUTH-018](#auth-018--일반-작업자worker의-관리자admin-전용-api-접근-차단) | 미구현 기능 | 일반 작업자(WORKER)의 관리자(ADMIN) 전용 API 접근 차단 | ADMIN 전용 API | 403 | BLOCKED | 역할별 인가 미구현 |

---

## 3. 상세 테스트 절차

### 3.1 CSRF 토큰 발급

#### AUTH-001 — 비로그인 상태에서 CSRF 토큰 발급
- **API**: `GET /api/v1/auth/csrf`
- **사전 조건**: 백엔드 서버(`dev` 프로필) 실행, Postman의 `localhost` 도메인 쿠키 전체 삭제(비로그인 상태)
- **테스트 절차**:
  1. Postman 우측 상단 **Cookies**를 클릭하여 `localhost`의 기존 쿠키(`access_token`, `XSRF-TOKEN`)를 모두 삭제한다.
  2. Method를 `GET`, URL을 `{{baseUrl}}/api/v1/auth/csrf`로 설정한다.
  3. **Authorization** 탭을 `No Auth`로 설정한 후 **Send**를 클릭한다.
  4. 응답 본문(Body)과 응답 헤더(Headers)의 `Set-Cookie`를 확인한다.
- **예상 결과**:
  - HTTP `200 OK`
  - 응답 JSON에 `token`(UUID 형식 문자열), `headerName`(`X-XSRF-TOKEN`), `parameterName`(`_csrf`) 포함
  - 응답 헤더에 `Set-Cookie: XSRF-TOKEN=...; Path=/` 포함 (`HttpOnly` 속성이 **없어야** 프론트엔드 JS에서 읽을 수 있음)
- **실제 결과**: HTTP `200 OK`, 응답 JSON(`token`, `headerName`, `parameterName`) 및 `Set-Cookie: XSRF-TOKEN` (`HttpOnly` 미포함) 정상 발급 확인
- **판정**: `PASS`

---

### 3.2 로그인

#### AUTH-002 — 정상 로그인 및 JWT 쿠키 발급
- **API**: `POST /api/v1/auth/login`
- **사전 조건**: 서버 실행, `DataInitializer`를 통해 `EMP-9612` 계정 시드 완료, `AUTH-001` 실행으로 `XSRF-TOKEN` 쿠키 확보
- **테스트 절차**:
  1. Method를 `POST`, URL을 `{{baseUrl}}/api/v1/auth/login`으로 설정한다.
  2. **Headers** 탭에 `X-XSRF-TOKEN: {XSRF-TOKEN 쿠키의 원본 값}`, `Content-Type: application/json`을 입력한다.
  3. **Body** 탭(`raw` - `JSON`)에 아래 데이터를 입력한 후 **Send**를 클릭한다.
     ```json
     {
       "workerId": "{{testWorkerId}}",
       "password": "{{testPassword}}"
     }
     ```
- **예상 결과**:
  - HTTP `200 OK`
  - 응답 JSON 본문에 `workerId`(`EMP-9612`), `name`, `plantCode`(`PLANT-ULSAN`), `role`(`ROLE_ADMIN`) 포함
  - 응답 헤더 `Set-Cookie`에 `access_token` 쿠키 발급 확인
- **실제 결과**: 예상 결과와 동일 (HTTP `200 OK`, 응답 JSON 사용자 정보 반환 및 `Set-Cookie: access_token` 발급 확인)
- **판정**: `PASS`

---

#### AUTH-003 — 응답 본문 JWT 미노출 확인 (XSS 방어)
- **API**: `POST /api/v1/auth/login`
- **사전 조건**: `AUTH-002` 정상 로그인 요청 실행 완료
- **테스트 절차**:
  1. `AUTH-002` 실행 후 반환된 응답 Body(JSON)의 전체 필드를 확인한다.
  2. JSON 내부에 `token`, `accessToken`, `jwt` 등의 필드가 존재하는지 검사한다.
- **예상 결과**:
  - 응답 JSON 본문에 JWT 문자열이나 `token` 필드가 **존재하지 않음** (`workerId`, `name`, `plantCode`, `role` 4개 필드만 존재)
- **실제 결과**: 예상 결과와 동일 (응답 JSON 본문 내 `token` 필드 미포함 및 사용자 정보만 반환 확인)
- **판정**: `PASS`

---

#### AUTH-004 — `access_token` 쿠키 보안 속성 검증
- **API**: `POST /api/v1/auth/login`
- **테스트 환경**: `dev`
- **테스트 목적**: JWT 쿠키의 보안 속성이 개발 환경(`application-dev.yml`) 설정과 일치하는지 검증
- **사전 조건**: `AUTH-002` 정상 로그인 요청 실행 완료
- **테스트 절차**:
  1. `AUTH-002` 응답의 **Headers** 탭에서 `Set-Cookie` 항목(또는 **Cookies** 탭의 `access_token` 상세 정보)을 확인한다.
  2. 쿠키에 설정된 디렉티브(`HttpOnly`, `SameSite`, `Path`, `Max-Age`, `Secure`)를 확인한다.
- **예상 결과**:
  - HTTP `200 OK` 및 `access_token` 쿠키 발급
  - `HttpOnly=true` (JavaScript `document.cookie` 접근 차단)
  - `SameSite=Lax`
  - `Path=/`
  - `Secure=false` (로컬 HTTP 환경)
  - `Max-Age=86400` (24시간)
- **실제 결과**:
  - HTTP `200 OK` 및 `access_token` 쿠키 발급 확인
  - `HttpOnly=true`, `SameSite=Lax`, `Path=/`, `Secure=false`, `Max-Age=86400` 확인
- **판정**: `PASS`
- **비고**:
  - `dev` 환경: JWT 유효기간 24시간 (`86400`초), `Secure=false`
  - `prod` 환경: JWT 유효기간 1시간 (`3600`초), `Secure=true`
  - 환경별 만료·보안 정책이 다르므로 테스트 기대값도 구분하여 관리하며, 운영 환경의 `Secure=true`와 만료 시간 1시간 설정은 운영 환경에서 별도로 검증 필요

---

#### AUTH-005 — 비밀번호 불일치 시 로그인 거부
- **API**: `POST /api/v1/auth/login`
- **사전 조건**: 서버 실행, `AUTH-001`을 통해 유효한 `XSRF-TOKEN` 쿠키 원본 값 확보, 기존 `access_token` 쿠키가 있다면 Postman Cookies에서 삭제
- **테스트 절차**:
  1. Method를 `POST`, URL을 `{{baseUrl}}/api/v1/auth/login`으로 설정한다.
  2. **Headers** 탭에 `X-XSRF-TOKEN: {XSRF-TOKEN 쿠키의 원본 값}`을 설정한다.
  3. **Body** 탭에 잘못된 비밀번호를 입력한 후 **Send**를 클릭한다.
     ```json
     {
       "workerId": "{{testWorkerId}}",
       "password": "wrong-password"
     }
     ```
- **예상 결과**:
  - HTTP `401 Unauthorized`
  - 표준 에러 응답 JSON 반환 (`status: 401`, 에러 메시지 포함)
  - 응답 헤더에 `access_token` 쿠키가 발급되지 않음
- **실제 결과**: 예상 결과와 동일 (HTTP `401 Unauthorized`, 표준 에러 응답 JSON 반환 및 `access_token` 쿠키 미발급 확인)
- **판정**: `PASS`

---

#### AUTH-006 — 존재하지 않는 사번 로그인 거부 및 계정 열거 방지
- **API**: `POST /api/v1/auth/login`
- **사전 조건**: 서버 실행, 유효한 `XSRF-TOKEN` 쿠키 원본 값 확보
- **테스트 절차**:
  1. Method를 `POST`, URL을 `{{baseUrl}}/api/v1/auth/login`으로 설정한다.
  2. **Headers** 탭에 `X-XSRF-TOKEN: {XSRF-TOKEN 쿠키의 원본 값}`을 설정한다.
  3. **Body** 탭에 DB에 존재하지 않는 사번(`EMP-NOT-EXIST`)을 입력한 후 **Send**를 클릭한다.
     ```json
     {
       "workerId": "EMP-NOT-EXIST",
       "password": "{{testPassword}}"
     }
     ```
  4. 반환된 에러 메시지를 `AUTH-005`(비밀번호 불일치)의 에러 메시지와 비교한다.
- **예상 결과**:
  - HTTP `401 Unauthorized`
  - 에러 메시지가 `AUTH-005`와 **완전히 동일함** (사번 존재 여부를 공격자가 유추할 수 없도록 계정 열거 공격 방지)
- **실제 결과**: 예상 결과와 동일 (HTTP `401 Unauthorized`, `AUTH-005`와 동일한 에러 메시지 반환 확인)
- **판정**: `PASS`

---

#### AUTH-007 — 필수값 누락 시 입력값 검증 동작 확인
- **API**: `POST /api/v1/auth/login`
- **사전 조건**: 서버 실행, 유효한 `XSRF-TOKEN` 쿠키 원본 값 확보
- **테스트 절차**:
  1. Method를 `POST`, URL을 `{{baseUrl}}/api/v1/auth/login`으로 설정한다.
  2. **Headers** 탭에 `X-XSRF-TOKEN: {XSRF-TOKEN 쿠키의 원본 값}`을 설정한다.
  3. **Body** 탭에 `workerId`를 빈 문자열(`""`)로 입력한 후 **Send**를 클릭한다.
     ```json
     {
       "workerId": "",
       "password": "{{testPassword}}"
     }
     ```
- **예상 결과**:
  - HTTP `400 Bad Request`
  - `@NotBlank` 및 `GlobalExceptionHandler`에 의해 `workerId` 필수 입력 검증 오류 메시지 반환
- **실제 결과**: 예상 결과와 동일 (HTTP `400 Bad Request`, `workerId` 필수 입력 검증 오류 메시지 반환 확인)
- **판정**: `PASS`

---

#### AUTH-008 — CSRF 토큰 누락 시 로그인 차단 (Login CSRF 방어)
- **API**: `POST /api/v1/auth/login`
- **사전 조건**: 서버 실행
- **테스트 절차**:
  1. Method를 `POST`, URL을 `{{baseUrl}}/api/v1/auth/login`으로 설정한다.
  2. **Headers** 탭에서 `X-XSRF-TOKEN` 헤더를 **체크 해제(제거)** 한다.
  3. **Body** 탭에 정상 계정 정보(`{{testWorkerId}}` / `{{testPassword}}`)를 입력한 후 **Send**를 클릭한다.
- **예상 결과**:
  - HTTP `403 Forbidden` (공격자 계정으로 강제 로그인시키는 Login CSRF 공격 차단)
- **실제 결과**: 예상 결과와 동일 (HTTP `403 Forbidden`, CSRF 토큰 누락 요청 차단 확인)
- **판정**: `PASS`

---

#### AUTH-009 — 위조된 CSRF 토큰으로 로그인 시도 시 차단
- **API**: `POST /api/v1/auth/login`
- **사전 조건**: 서버 실행, `AUTH-001`로 `XSRF-TOKEN` 쿠키 보유 상태
- **테스트 절차**:
  1. Method를 `POST`, URL을 `{{baseUrl}}/api/v1/auth/login`으로 설정한다.
  2. **Headers** 탭의 `X-XSRF-TOKEN` 값에 쿠키와 다른 임의의 문자열(`invalid-csrf-token`)을 입력한다.
  3. **Body** 탭에 정상 계정 정보(`{{testWorkerId}}` / `{{testPassword}}`)를 입력한 후 **Send**를 클릭한다.
- **예상 결과**:
  - HTTP `403 Forbidden`
- **실제 결과**: 예상 결과와 동일 (HTTP `403 Forbidden`, 위조된 CSRF 토큰 요청 차단 확인)
- **판정**: `PASS`

---

### 3.3 보호된 API 접근

#### AUTH-010 — 유효한 JWT 쿠키로 보호된 API 정상 접근
- **API**: `GET /api/v1/items`
- **사전 조건**: 서버 실행, 품목 조회 API 존재, `AUTH-002` 로그인 성공으로 Postman에 유효한 `access_token` 쿠키가 저장된 상태
- **테스트 절차**:
  1. Method를 `GET`, URL을 `{{baseUrl}}/api/v1/items`로 설정한다.
  2. **Authorization** 탭을 `No Auth`로 설정한다 (별도 `Authorization` 헤더 없이 쿠키만 전송).
  3. **Send**를 클릭한다.
- **예상 결과**:
  - HTTP `200 OK`
  - 품목 목록 JSON 배열 정상 반환
- **실제 결과**: 예상 결과와 동일 (HTTP `200 OK`, 품목 목록 JSON 배열 정상 반환 확인)
- **판정**: `PASS`

---

#### AUTH-011 — JWT 없이 보호된 API(품목 조회) 접근 차단
- **API**: `GET /api/v1/items`
- **사전 조건**: 서버 실행, 품목 조회 API 존재
- **테스트 절차**:
  1. Postman 우측 상단 **Cookies**에서 `access_token` 쿠키를 삭제한다.
  2. Method를 `GET`, URL을 `{{baseUrl}}/api/v1/items`로 설정한다.
  3. **Authorization** 탭을 `No Auth`로 설정한 후 **Send**를 클릭한다.
- **예상 결과**:
  - HTTP `401 Unauthorized`
  - 인증 실패 표준 에러 JSON 반환
- **실제 결과**: 예상 결과와 동일 (HTTP `401 Unauthorized`, 인증 실패 표준 에러 JSON 반환 확인)
- **판정**: `PASS`

---

#### AUTH-012 — 위조/변조된 JWT 쿠키로 접근 시 차단
- **API**: `GET /api/v1/items`
- **사전 조건**: 서버 실행, `AUTH-002` 로그인을 통해 `access_token` 쿠키가 저장된 상태
- **테스트 절차**:
  1. Postman 우측 상단 **Cookies**를 열고 `localhost`의 `access_token` 쿠키 값을 클릭한다.
  2. JWT 문자열의 마지막 서명(Signature) 부분 끝 글자 2~3개를 임의의 다른 문자로 수정한 뒤 **Save**를 누른다.
  3. `GET {{baseUrl}}/api/v1/items` 요청을 **Send**한다.
- **예상 결과**:
  - HTTP `401 Unauthorized`
  - 서버 콘솔 로그에 유효하지 않은 JWT 서명 관련 경고 기록
- **실제 결과**: 예상 결과와 동일 (HTTP `401 Unauthorized`, 위조된 JWT 서명 검증 실패 및 접근 차단 확인)
- **판정**: `PASS`

---

#### AUTH-013 — 만료된 JWT 쿠키로 접근 시 차단
- **API**: `GET /api/v1/items`
- **사전 조건**: `application.yml`의 `jwt.expiration`을 임시로 짧은 시간(예: `5000` = 5초)으로 수정 후 서버 재시작
- **테스트 절차**:
  1. `AUTH-001`(CSRF 발급) 및 `AUTH-002`(로그인)를 수행하여 `access_token` 쿠키를 발급받는다.
  2. 쿠키의 `Max-Age`(5초)가 지나면 Postman이 쿠키를 자동 삭제하여 단순히 '쿠키 없음(AUTH-011)'과 동일해지므로, **5초가 지나기 전에 Postman Cookies에서 발급된 `access_token`의 JWT 문자열 값을 미리 복사**해 둔다 (또는 쿠키의 `Expires`/`Max-Age`를 미래 시점으로 늘려 쿠키 자체는 삭제되지 않게 유지한다).
  3. 토큰 자체의 만료 시간(5초 이상)이 지날 때까지 대기한다.
  4. Postman Cookies에 복사해 둔 **만료된 JWT 문자열**을 `access_token` 쿠키로 다시 등록(또는 유지)하여 요청에 실제로 만료된 토큰이 포함되도록 한 뒤, `GET {{baseUrl}}/api/v1/items` 요청을 **Send**한다.
  5. **(주의)** 테스트 완료 후 `application-dev.yml`의 `jwt.expiration` 값을 원래대로(`86400000`) 원복하고 서버를 재시작한다.
- **예상 결과**:
  - HTTP `401 Unauthorized`
  - 쿠키 누락이 아닌 **만료된 JWT 전송**으로 인해 서버(`JwtTokenProvider`)에서 만료 예외(`ExpiredJwtException`)가 감지되고 인증 실패 응답 반환
- **실제 결과**: 예상 결과와 동일 (HTTP `401 Unauthorized`, 만료된 JWT 전송 시 서버 만료 검증에 의한 접근 차단 확인 및 설정 원복 완료)
- **판정**: `PASS`

---

#### AUTH-014 — `Bearer undefined` 헤더 포함 시 쿠키 폴백 인증
- **API**: `GET /api/v1/items`
- **사전 조건**: 서버 실행, `AUTH-002` 로그인 완료로 유효한 `access_token` 쿠키 보유 상태
- **테스트 절차**:
  1. Method를 `GET`, URL을 `{{baseUrl}}/api/v1/items`로 설정한다.
  2. **Headers** 탭에 수동으로 `Authorization: Bearer undefined` (또는 `Bearer null`)를 추가한다.
  3. **Send**를 클릭한다.
- **예상 결과**:
  - HTTP `200 OK`
  - `JwtAuthenticationFilter`가 유효하지 않은 플레이스홀더(`undefined`/`null`) 헤더를 무시하고 `access_token` 쿠키로 폴백하여 정상 인증 처리
- **실제 결과**: 예상 결과와 동일 (HTTP `200 OK`, `Bearer undefined` 헤더 무시 및 `access_token` 쿠키 폴백 인증 정상 동작 확인)
- **판정**: `PASS`

---

#### AUTH-015 — 로그인 상태에서 CSRF 토큰 없는 상태 변경 요청 차단
- **API**: `POST /api/v1/pop/start`
- **사전 조건**: 서버 실행, `AUTH-002` 로그인 완료로 유효한 `access_token` 쿠키 보유 상태
- **테스트 절차**:
  1. Method를 `POST`, URL을 `{{baseUrl}}/api/v1/pop/start`로 설정한다.
  2. **Headers** 탭에서 `X-XSRF-TOKEN` 헤더를 **제거(체크 해제)** 한다.
  3. **Body** 탭에 빈 JSON(`{}`)을 넣고 **Send**를 클릭한다.
- **예상 결과**:
  - HTTP `403 Forbidden` (비즈니스 로직이나 `@Valid` 본문 검증에 도달하기 전에 Spring Security `CsrfFilter`에서 먼저 차단됨)
- **실제 결과**: 예상 결과와 동일 (HTTP `403 Forbidden`, 로그인 상태에서도 CSRF 토큰 누락된 변경 요청 차단 확인)
- **판정**: `PASS`

---

### 3.4 미구현 기능 (구현 후 실행 예정)

#### AUTH-016 — 로그아웃 시 `access_token` 쿠키 만료 처리
- **API**: `POST /api/v1/auth/logout`
- **사전 조건**: 서버 실행, 로그아웃 API 구현 완료, `AUTH-002` 로그인 상태 및 유효한 `XSRF-TOKEN` 확보
- **테스트 절차**:
  1. Method를 `POST`, URL을 `{{baseUrl}}/api/v1/auth/logout`으로 설정한다.
  2. **Headers** 탭에 `X-XSRF-TOKEN` 값을 설정한 후 **Send**를 클릭한다.
  3. 응답 헤더의 `Set-Cookie`를 확인한다.
- **예상 결과**:
  - HTTP `200 OK`
  - 응답 헤더에 `Set-Cookie: access_token=; Max-Age=0; Path=/; HttpOnly`가 포함되어 브라우저/Postman의 쿠키가 즉시 삭제됨
- **실제 결과**: 미실행 (로그아웃 API 미구현)
- **판정**: `BLOCKED`

---

#### AUTH-017 — 로그아웃 후 보호된 API 재접근 차단
- **API**: `GET /api/v1/items`
- **사전 조건**: `AUTH-016`(로그아웃) 실행 완료 직후 상태
- **테스트 절차**:
  1. `AUTH-016` 실행 직후 쿠키를 수동으로 건드리지 않은 상태에서 `GET {{baseUrl}}/api/v1/items` 요청을 **Send**한다.
- **예상 결과**:
  - HTTP `401 Unauthorized`
- **실제 결과**: 미실행 (로그아웃 API 미구현)
- **판정**: `BLOCKED`

---

#### AUTH-018 — 일반 작업자(WORKER)의 관리자(ADMIN) 전용 API 접근 차단
- **API**: 관리자 전용 엔드포인트 (역할별 인가 정책 적용 대상 API)
- **사전 조건**: 서버 실행, 역할별 접근 제어(`hasRole("ADMIN")`) 구현 완료
- **테스트 절차**:
  1. `POST /api/v1/auth/login`으로 일반 작업자 계정(`EMP-1001` / `{{testPassword}}`, `ROLE_WORKER`)으로 로그인한다.
  2. 발급받은 `access_token` 쿠키를 유지한 상태로 관리자(ADMIN) 전용 API를 호출한다.
- **예상 결과**:
  - HTTP `403 Forbidden` (인증은 되었으나 권한 부족으로 인가 거부)
- **실제 결과**: 미실행 (역할별 접근 제한 미구현)
- **판정**: `BLOCKED`

---

## 4. 결과 요약

| 구분 | 건수 |
|---|---|
| 전체 | 18 |
| PASS | 15 |
| FAIL | 0 |
| NOT RUN | 0 |
| BLOCKED | 3 |

## 5. 발견된 이슈

| 이슈 ID | 관련 TC | 내용 | 원인 | 조치 | 상태 |
|---|---|---|---|---|---|
| | | | | | |
