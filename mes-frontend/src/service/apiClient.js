import axios from 'axios';
import { BASE_API_URL } from '../common/constants';
import { authHeader } from './token.service';

/**
 * [FlowCraft MES 공통 Axios 클라이언트]
 * - BASE_API_URL 연동
 * - authHeader()를 통한 JWT Bearer 토큰 자동 주입
 */
const apiClient = axios.create({
  baseURL: `${BASE_API_URL}/api/v1`,
  timeout: 3000,
  withCredentials: true,
});

// 요청 인터셉터: 토큰 자동 주입
apiClient.interceptors.request.use(
  (config) => {
    const headers = authHeader();
    if (headers.authorization) {
      config.headers.authorization = headers.authorization;
    }
    return config;
  },
  (error) => Promise.reject(error)
);

// 응답 인터셉터: ApiResponse 규격 자동 언래핑
apiClient.interceptors.response.use(
  (response) => {
    if (response.data && typeof response.data.success !== 'undefined') {
      return response.data;
    }
    return { success: true, data: response.data };
  },
  (error) => {
    console.warn('[API Client Error]:', error.message || error);
    return Promise.reject(error);
  }
);

export default apiClient;
