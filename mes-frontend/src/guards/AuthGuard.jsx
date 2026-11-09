import React from 'react';
import { Navigate, useLocation } from 'react-router-dom';
import useUserStore from '../store/userStore';
import { Loader2 } from 'lucide-react';

/**
 * [Route AuthGuard - 접근 권한 검사기]
 * - checking: 서버에서 쿠키 세션 복원 중일 때 로딩 화면 렌더링 (화면 깜빡임 FOUC 방어)
 * - unauthenticated: 비로그인 시 원래 접근하려던 경로를 기억하며 /login으로 이동
 * - authenticated: 권한(Role) 검사 통과 시 정상 렌더링, 권한 부족 시 /403 이동
 */
export default function AuthGuard({ children, roles }) {
  const location = useLocation();
  const currentUser = useUserStore((state) => state.user);
  const authStatus = useUserStore((state) => state.authStatus);

  // 1. 서버 세션 확인 중일 때: 로딩 스피너 표시 (리다이렉트 보류)
  if (authStatus === 'checking') {
    return (
      <div style={{
        minHeight: '100vh',
        display: 'flex',
        flexDirection: 'column',
        alignItems: 'center',
        justifyContent: 'center',
        background: '#090d16',
        color: '#38bdf8',
        gap: '12px'
      }}>
        <Loader2 size={32} className="spin" style={{ animation: 'spin 1s linear infinite' }} />
        <span style={{ fontSize: '0.85rem', color: 'var(--text-muted)' }}>
          보안 세션 확인 중...
        </span>
      </div>
    );
  }

  // 2. 비로그인 상태일 경우: 원래 가려던 전체 경로를 state에 담아 /login으로 이동
  if (!currentUser) {
    const from = location.pathname + location.search + location.hash;
    return <Navigate to="/login" state={{ from }} replace />;
  }

  // 3. 권한 부족 시: 403(접근 권한 없음) 페이지로 이동
  if (roles?.length > 0 && !roles.includes(currentUser.role)) {
    return <Navigate to="/403" replace />;
  }

  // 4. 모든 검사 통과 시 정상 화면 렌더링
  return children;
}