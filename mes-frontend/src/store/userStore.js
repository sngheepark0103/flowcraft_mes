import { create } from 'zustand';
import { persist } from 'zustand/middleware';

/**
 * [FlowCraft MES 사용자 전역 상태 스토어 - Zustand]
 * 
 * - 보안 아키텍처:
 *   1) 실제 자격 증명(JWT)은 브라우저 HttpOnly 쿠키에 보관되며 localStorage에 저장하지 않습니다.
 *   2) 앱 기동 시 GET /auth/me를 통해 쿠키 유효성을 확인하므로, persist 없이 순수 메모리 상태로 관리합니다.
 *   3) authStatus: 'checking' | 'authenticated' | 'unauthenticated' 3단계 상태 관리
 */

export const useUserStore = create((set) => ({
  user: null,
  authStatus: 'checking', // 앱 최소 실행 시 서버 인증 상태 확인 중

  // 로그인 성공 또는 /auth/me 검증 완료 시 사용자 정보 저장
  setCurrentUser: (user) =>
    set({
      user,
      authStatus: 'authenticated',
    }),

  // 비로그인 상태 확정 (쿠키 없음/만료)
  setUnauthenticated: () =>
    set({
      user: null,
      authStatus: 'unauthenticated',
    }),

  // 로그아웃 시 상태 초기화
  clearCurrentUser: () =>
    set({
      user: null,
      authStatus: 'unauthenticated',
    }),
}));



export default useUserStore;