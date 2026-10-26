import { create } from 'zustand';
import { persist } from 'zustand/middleware';
import { Role } from '../models/Role';

/**
 * [FlowCraft MES 사용자 전역 상태 스토어 - Zustand]
 * 
 * - Spring Security 로그인 시 발급받은 사용자 정보와 토큰을 보관합니다.
 * - persist 미들웨어를 통해 브라우저 localStorage에 자동 저장되어 새로고침해도 로그인이 유지됩니다.
 */
export const SET_CURRENT_USER = 'SET_CURRENT_USER';
export const CLEAR_CURRENT_USER = 'CLEAR_CURRENT_USER';

export const userStore = create(
  persist(
    (set) => ({
      // 현재 로그인 사용자 정보 (기본값: 개발/테스트 편의를 위해 박승희 연구원 계정 기본 세팅)
      user: {
        workerId: 'EMP-9612',
        workerName: '박승희 연구원',
        role: Role.ADMIN,
        token: null,
      },

      // 로그인 시 사용자 정보 저장
      setCurrentUser: (user) =>
        set({
          user,
          lastAction: SET_CURRENT_USER,
        }),

      // 로그아웃 시 사용자 정보 초기화
      clearCurrentUser: () =>
        set({
          user: null,
          lastAction: CLEAR_CURRENT_USER,
        }),
    }),
    {
      name: 'flowcraft_current_user', // localStorage 키 이름
    }
  )
);

export default userStore;
