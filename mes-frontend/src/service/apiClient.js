import axios from 'axios';
import { BASE_API_URL } from '../common/constants';
import userStore from '../store/userStore';

const CSRF_METHODS = ['post', 'put', 'patch', 'delete'];

/**
 * 브라우저 쿠키에서 특정 이름(예: XSRF-TOKEN)의 원본 값을 추출하는 헬퍼 함수
 */
function getCookie(name) {
  const matches = document.cookie.match(
    new RegExp('(?:^|; )' + name.replace(/([.$?*|{}()[\]\\/+^])/g, '\\$1') + '=([^;]*)')
  );
  return matches ? decodeURIComponent(matches[1]) : undefined;
}

/**
 * [FlowCraft MES 공통 Axios 클라이언트]
 * - withCredentials: true -> HttpOnly 쿠키(access_token) 및 XSRF-TOKEN 자동 송수신
 * - 상태 변경 요청(POST, PUT, DELETE, PATCH) 시 X-XSRF-TOKEN 헤더 자동 주입
 */
const apiClient = axios.create({
  baseURL: `${BASE_API_URL}/api/v1`,
  timeout: 10000,
  withCredentials: true
});

// 요청 인터셉터: 상태 변경 메서드에만 X-XSRF-TOKEN 헤더 주입
apiClient.interceptors.request.use(
  (config) => {
    const method = config.method?.toLowerCase();
    if (CSRF_METHODS.includes(method)) {
      const csrfToken = getCookie('XSRF-TOKEN');
      if (csrfToken) {
        config.headers['X-XSRF-TOKEN'] = csrfToken;
      }
    }
    return config;
  },
  (error) => Promise.reject(error)
);

// 응답 인터셉터: 백엔드 ApiResponse 객체 그대로 반환 및 401 세션 만료 제어
apiClient.interceptors.response.use(
  (response) => {
    return response.data;
  },
  (error) => {
    const isLoginRequest = error.config?.url?.includes('/auth/login');
    if (error.response?.status === 401 && !isLoginRequest) {
      userStore.getState().clearCurrentUser();
    }
    console.warn('[API Client Error]:', error.response?.data?.message ?? error.message);
    return Promise.reject(error);
  }
);
export default apiClient;