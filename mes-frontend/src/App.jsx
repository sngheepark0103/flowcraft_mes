// 사용자정보를 직접 가져오지 않고, AuthGuard 컴포넌트에 인증 확인을 맡기고 있다. 

import React from 'react';
import { Routes, Route, Navigate } from 'react-router-dom';
import AdminLayout from './components/layout/AdminLayout';
import AuthGuard from './guards/AuthGuard';
import { Role } from './models/Role';

// 도메인별 뷰 컴포넌트 임포트
import DashboardView from './views/dashboard/DashboardView';
import MasterDataView from './views/master/MasterDataView';
import OrderListView from './views/order/OrderListView';
import LotTraceView from './views/inventory/LotTraceView';
import PopTerminalView from './views/pop/PopTerminalView';
import LoginView from './views/login/LoginView';
import NotFound401 from './views/unauthorized/NotFound401';

// 메뉴 진입 시 표시되는 심플 안내용 래퍼 컴포넌트
function ModulePlaceholder({ title, desc }) {
  return (
    <div>
      <div style={{ marginBottom: '24px' }}>
        <h1 style={{ fontSize: '1.6rem', fontWeight: 800, color: '#fff' }}>{title}</h1>
        <p style={{ fontSize: '0.875rem', color: 'var(--text-muted)', marginTop: '4px' }}>{desc}</p>
      </div>
      <div className="glass-panel" style={{ padding: '36px', textAlign: 'center', color: 'var(--text-dim)' }}>
        현재 <strong>{title}</strong> 모듈이 준비 중입니다. 백엔드 REST API 연동 및 테이블 그리드를 순차적으로 개발할 수 있습니다.
      </div>
    </div>
  );
}

export default function App() {
  return (
    <Routes>
        {/* 공개 라우트 (인증 불필요) */}
        <Route path="/login" element={<LoginView />} />
        <Route path="/401" element={<NotFound401 />} />

        {/* 보호된 라우트: PC 관리자 시스템 (AuthGuard 적용) */}
        {/* 1. 종합 현황판 */}
        <Route
          path="/"
          element={
            <AuthGuard roles={[Role.ADMIN, Role.MANAGER, Role.WORKER]}>
              <AdminLayout><DashboardView /></AdminLayout>
            </AuthGuard>
          }
        />

        {/* 2. 기준정보 및 10개 소메뉴 */}
        <Route path="/master" element={<AuthGuard><AdminLayout><MasterDataView /></AdminLayout></AuthGuard>} />
        <Route path="/master/products" element={<AuthGuard><AdminLayout><MasterDataView /></AdminLayout></AuthGuard>} />
        <Route path="/master/materials" element={<AuthGuard><AdminLayout><ModulePlaceholder title="자재정보 관리" desc="원자재, 부자재 규격 및 사급자재 품목 마스터 정의 화면입니다." /></AdminLayout></AuthGuard>} />
        <Route path="/master/equipments" element={<AuthGuard><AdminLayout><ModulePlaceholder title="설비정보 관리" desc="공장 라인별 가공 설비, 측정기 스펙 및 점검 기준 정보 관리 화면입니다." /></AdminLayout></AuthGuard>} />
        <Route path="/master/users" element={<AuthGuard><AdminLayout><ModulePlaceholder title="사용자정보 관리" desc="작업자 사번, 소속 부서 및 시스템 계정 관리 화면입니다." /></AdminLayout></AuthGuard>} />
        <Route path="/master/partners" element={<AuthGuard><AdminLayout><ModulePlaceholder title="거래처정보 관리" desc="고객사 및 원자재 공급사, 열처리/도금 외주 협력사 정보 관리 화면입니다." /></AdminLayout></AuthGuard>} />
        <Route path="/master/tools" element={<AuthGuard><AdminLayout><ModulePlaceholder title="치공구정보 관리" desc="절삭 공구(Tool), 밀링 척, 특수 치구 지그 수명 및 재고 관리 화면입니다." /></AdminLayout></AuthGuard>} />
        <Route path="/master/roles" element={<AuthGuard><AdminLayout><ModulePlaceholder title="권한관리" desc="관리자, 생산기술, 작업자별 메뉴 접근 및 수정 권한 RBAC 설정 화면입니다." /></AdminLayout></AuthGuard>} />
        <Route path="/master/tact-times" element={<AuthGuard><AdminLayout><ModulePlaceholder title="표준공수관리" desc="품목 및 공정별 표준 Tact Time, 세팅 시간(Setup Time) 관리 화면입니다." /></AdminLayout></AuthGuard>} />
        <Route path="/master/notices" element={<AuthGuard><AdminLayout><ModulePlaceholder title="공지사항" desc="생산 현장 지침 및 사내 표준 작업 안전 공지사항 화면입니다." /></AdminLayout></AuthGuard>} />


        {/* 3. MES 핵심 업무 대메뉴들 */}
        <Route path="/material" element={<AuthGuard><AdminLayout><ModulePlaceholder title="자재관리" desc="원자재 수입 검사, 입고 등록 및 생산 현장 불출 관리 화면입니다." /></AdminLayout></AuthGuard>} />
        <Route path="/orders" element={<AuthGuard><AdminLayout><OrderListView /></AdminLayout></AuthGuard>} />
        <Route path="/document" element={<AuthGuard><AdminLayout><ModulePlaceholder title="문서관리" desc="도면, 작업표준서, 검사 성적서 및 공정 이력 문서 중앙 관리 화면입니다." /></AdminLayout></AuthGuard>} />
        <Route path="/production" element={<AuthGuard><AdminLayout><OrderListView /></AdminLayout></AuthGuard>} />
        <Route path="/shipping" element={<AuthGuard><AdminLayout><ModulePlaceholder title="출하관리" desc="완제품 출하 검사 합격품 패킹 및 고객사 납품 출고증 발행 화면입니다." /></AdminLayout></AuthGuard>} />
        <Route path="/inventory" element={<AuthGuard><AdminLayout><LotTraceView /></AdminLayout></AuthGuard>} />
        <Route path="/equipment" element={<AuthGuard><AdminLayout><ModulePlaceholder title="설비관리" desc="설비 종합 효율(OEE), 가동률 모니터링 및 예방 보전 일정 관리 화면입니다." /></AdminLayout></AuthGuard>} />
        <Route path="/quality" element={<AuthGuard><AdminLayout><ModulePlaceholder title="품질관리" desc="공정 중 자주검사, 초중종물 검사 및 불량 원인 분석 화면입니다." /></AdminLayout></AuthGuard>} />
        <Route path="/system" element={<AuthGuard><AdminLayout><ModulePlaceholder title="시스템관리" desc="데이터베이스 백업, 시스템 로그 및 보안 설정 관리 화면입니다." /></AdminLayout></AuthGuard>} />
        <Route path="/scm" element={<AuthGuard><AdminLayout><ModulePlaceholder title="SCM관리" desc="공급망 공급사 납기 진척도 및 외주 가공 발주 관리 화면입니다." /></AdminLayout></AuthGuard>} />

        {/* 4. 현장 POP 단말기 (풀스크린 태블릿 최적화 라우트) */}
        <Route
          path="/pop"
          element={
            <AuthGuard roles={[Role.ADMIN, Role.MANAGER, Role.WORKER]}>
              <PopTerminalView />
            </AuthGuard>
          }
        />

        {/* Fallback */}
        <Route path="*" element={<Navigate to="/" replace />} />
      </Routes>
  );
}
