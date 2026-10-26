import React from 'react';
import { Navigate } from 'react-router-dom';
import userStore from '../store/userStore';

/**
 * [Route AuthGuard - 접근 권한 검사기]
 * 
 * - 미인증 사용자 또는 권한(Role)이 부족한 사용자의 접근을 차단합니다.
 * - roles prop에 허용할 Role 배열을 전달합니다 (예: roles={[Role.ADMIN, Role.MANAGER]})
 */
export default function AuthGuard({ children, roles }) {
  const currentUser = userStore((state) => state.user);

  // 1. 비로그인 상태일 경우 로그인 페이지로 리다이렉트
  if (!currentUser) {
    return <Navigate to="/login" replace />;
  }

  // 2. 권한 제한이 설정되어 있고, 사용자의 Role이 해당 권한 목록에 없는 경우 401 권한 없음 페이지로 이동
  if (roles && roles.length > 0 && !roles.includes(currentUser.role)) {
    return <Navigate to="/401" replace />;
  }

  // 3. 권한 검과 통과 시 자식 컴포넌트 정상 렌더링
  return children;
}
