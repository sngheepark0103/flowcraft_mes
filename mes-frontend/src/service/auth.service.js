import apiClient from "./apiClient";
import userStore from '../store/userStore';

/**
 * [FlowCraft MES 사용자 인증 서비스]
 * - 대기업 보안 아키텍처 준수: 순수 HttpOnly 쿠키 기반 인증 + SPA 이중 CSRF 방어
 */
export const authService = {
    /**
     * 1. CSRF 토큰 쿠키 발급
     * - 비로그인 상태 또는 화면 초기 진입 시 호출하여 'XSRF-TOKEN' 쿠키 확보
     */
    getCsrfToken: async () => {
        return await apiClient.get('/auth/csrf');
    },

    /**
     * 2. 작업자 로그인
     * - Login CSRF 방어를 위해 반드시 CSRF 토큰을 선확보한 후 로그인 요청을 수행합니다.
     * - 성공 시: 브라우저에 HttpOnly access_token 쿠키 발급, 바디로 사용자 프로필 반환
     * @param {string} workerId 작업자 사번 (예: EMP-9612)
     * @param {string} password 비밀번호
     * @returns {Promise<{
     *   workerId: string,
     *   workerName: string,
     *   plantCode: string,
     *   role: string
     * }>} 사용자 프로필 정보
     */
    login: async (workerId, password) => {
        // 1) CSRF 토큰 사전 확보
        await apiClient.get('/auth/csrf');

        // 2) 실제 로그인 요청
        const apiResponse = await apiClient.post('/auth/login', {
            workerId: workerId.trim(),
            password,
        });

        // 3) 백엔드 응답(ApiResponse<LoginSuccessResponse>)에서 데이터 추출 및 프론트 규격 통일
        const profile = apiResponse.data;
        return {
            workerId: profile.workerId,
            workerName: profile.name, // 백엔드의 name을 프론트의 workerName으로 단일화
            plantCode: profile.plantCode,
            role: profile.role,
        };
    },

    /**
     * 3. 현재 세션 사용자 정보 조회 (GET /auth/me)
     * - 브라우저 새로고침 시 HttpOnly 쿠키의 유효성을 백엔드에서 검증하고 프로필을 복원합니다.
     */
    getMe: async () => {
        const apiResponse = await apiClient.get('/auth/me');
        const profile = apiResponse.data;
        return {
            workerId: profile.workerId,
            workerName: profile.name,
            plantCode: profile.plantCode,
            role: profile.role,
        };
    },

    /**
     * 4. 작업자 로그아웃
     * - 백엔드에 Set-Cookie(access_token, Max-Age=0) 요청으로 쿠키를 파기하고,
     *   프론트엔드 Zustand 스토어의 사용자 상태도 즉시 초기화합니다.
     */
    logout: async () => {
        try {
            await apiClient.post('/auth/logout');
        } catch (error) {
            console.warn('[authService.logout] 서버 쿠키 파기 실패(네트워크 오류 등):', error);
        } finally {
            userStore.getState().clearCurrentUser();
        }
    },
};

export default authService;