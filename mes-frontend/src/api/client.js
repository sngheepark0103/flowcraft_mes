import axios from 'axios';

// Vite 환경 변수에서 백엔드 기본 URL 로드 (기본값: Spring Boot 8080 포트)
const BASE_URL = import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080/api/v1';

const apiClient = axios.create({
  baseURL: BASE_URL,
  timeout: 3000, // 3초 내 응답 없을 시 타임아웃
  headers: {
    'Content-Type': 'application/json',
  },
  withCredentials: true,
});

// 응답 인터셉터: 백엔드의 표준 규격 ApiResponse<T> ({ success, code, message, data }) 처리
apiClient.interceptors.response.use(
  (response) => {
    // ApiResponse 규격인 경우 내부 data 반환, 아닐 경우 전체 응답 반환
    if (response.data && typeof response.data.success !== 'undefined') {
      return response.data;
    }
    return { success: true, data: response.data };
  },
  (error) => {
    // 네트워크 오류 또는 서버 에러 처리
    console.warn('[API Client Error]:', error.message || error);
    return Promise.reject(error);
  }
);

export default apiClient;
