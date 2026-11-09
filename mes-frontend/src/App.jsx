import React, { useEffect } from 'react';
import { Routes, Route, Navigate, Outlet } from 'react-router-dom';
import AdminLayout from './components/layout/AdminLayout';
import AuthGuard from './guards/AuthGuard';
import { Role } from './models/Role';
import useUserStore from './store/userStore';
import authService from './service/auth.service';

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
  const setCurrentUser = useUserStore((state) => state.setCurrentUser);
  const setUnauthenticated = useUserStore((state) => state.setUnauthenticated);

  useEffect(() => {
    // 앱 기동 시 백엔드 HttpOnly 쿠키 검증 및 세션 프로필 복원
    const restoreSession = async () => {
      try {
        const profile = await authService.getMe();
        setCurrentUser(profile);
      } catch (error) {
        if (error.response?.status === 401) {
          setUnauthenticated();
          return;
        }
        console.error('[Auth Initialization Error]:', error);
        setUnauthenticated();
      }
    };

    restoreSession();
  }, [setCurrentUser, setUnauthenticated]);

  return (
    <Routes>
      {/* 1. 공개 라우트 (인증 불필요) */}
      <Route path="/login" element={<LoginView />} />
      <Route path="/401" element={<NotFound401 />} />
      <Route path="/403" element={<NotFound401 />} />

      {/* 2. 현장 POP 단말기 (현장 작업자 WORKER / MANAGER / ADMIN 모두 접근 가능, 단독 풀스크린) */}
      <Route
        path="/pop"
        element={
          <AuthGuard roles={[Role.ADMIN, Role.MANAGER, Role.WORKER]}>
            <PopTerminalView />
          </AuthGuard>
        }
      />

      {/* 3. PC 관리자 시스템 그룹 (중첩 라우팅: ADMIN과 MANAGER 접근 가능) */}
      <Route
        element={
          <AuthGuard roles={[Role.ADMIN, Role.MANAGER]}>
            <AdminLayout>
              <Outlet />
            </AdminLayout>
          </AuthGuard>
        }
      >
        {/* 기본 메인 화면 (index 라우트 표준 문법) */}
        <Route index element={<DashboardView />} />

        {/* 기준정보 마스터 (상대 경로 적용) */}
        <Route path="master" element={<MasterDataView />} />
        <Route path="master/products" element={<MasterDataView />} />
        <Route path="master/materials" element={<ModulePlaceholder title="자재정보 관리" desc="원자재, 부자재 규격 및 사급자재 품목 마스터 정의 화면입니다." />} />
        <Route path="master/equipments" element={<ModulePlaceholder title="설비정보 관리" desc="공장 라인별 가공 설비, 측정기 스펙 및 점검 기준 정보 관리 화면입니다." />} />

        {/* 사용자/권한 관리는 오직 ADMIN만 접근 가능하도록 이중 가드 */}
        <Route path="master/users" element={<AuthGuard roles={[Role.ADMIN]}><ModulePlaceholder title="사용자정보 관리" desc="작업자 사번, 소속 부서 및 시스템 계정 관리 화면입니다." /></AuthGuard>} />
        <Route path="master/roles" element={<AuthGuard roles={[Role.ADMIN]}><ModulePlaceholder title="권한관리" desc="관리자, 생산기술, 작업자별 메뉴 접근 및 수정 권한 RBAC 설정 화면입니다." /></AuthGuard>} />

        <Route path="master/partners" element={<ModulePlaceholder title="거래처정보 관리" desc="고객사 및 원자재 공급사, 열처리/도금 외주 협력사 정보 관리 화면입니다." />} />
        <Route path="master/tools" element={<ModulePlaceholder title="치공구정보 관리" desc="절삭 공구(Tool), 밀링 척, 특수 치구 지그 수명 및 재고 관리 화면입니다." />} />
        <Route path="master/tact-times" element={<ModulePlaceholder title="표준공수관리" desc="품목 및 공정별 표준 Tact Time, 세팅 시간(Setup Time) 관리 화면입니다." />} />
        <Route path="master/notices" element={<ModulePlaceholder title="공지사항" desc="생산 현장 지침 및 사내 표준 작업 안전 공지사항 화면입니다." />} />

        {/* MES 핵심 업무 대메뉴들 (상대 경로 적용) */}
        <Route path="material" element={<ModulePlaceholder title="자재관리" desc="원자재 수입 검사, 입고 등록 및 생산 현장 불출 관리 화면입니다." />} />
        <Route path="orders" element={<OrderListView />} />
        <Route path="document" element={<ModulePlaceholder title="문서관리" desc="도면, 작업표준서, 검사 성적서 및 공정 이력 문서 중앙 관리 화면입니다." />} />
        <Route path="production" element={<OrderListView />} />
        <Route path="shipping" element={<ModulePlaceholder title="출하관리" desc="완제품 출하 검사 합격품 패킹 및 고객사 납품 출고증 발행 화면입니다." />} />
        <Route path="inventory" element={<LotTraceView />} />
        <Route path="equipment" element={<ModulePlaceholder title="설비관리" desc="설비 종합 효율(OEE), 가동률 모니터링 및 예방 보전 일정 관리 화면입니다." />} />
        <Route path="quality" element={<ModulePlaceholder title="품질관리" desc="공정 중 자주검사, 초중종물 검사 및 불량 원인 분석 화면입니다." />} />
        <Route path="scm" element={<ModulePlaceholder title="SCM관리" desc="공급망 공급사 납기 진척도 및 외주 가공 발주 관리 화면입니다." />} />

        {/* 시스템관리 (오직 시스템 총괄 관리자 ADMIN만 접근 가능) */}
        <Route path="system" element={<AuthGuard roles={[Role.ADMIN]}><ModulePlaceholder title="시스템관리" desc="데이터베이스 백업, 시스템 로그 및 보안 설정 관리 화면입니다." /></AuthGuard>} />
      </Route>

      {/* 4. 잘못된 경로는 메인으로 리다이렉트 */}
      <Route path="*" element={<Navigate to="/" replace />} />
    </Routes>
  );
}