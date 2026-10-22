import apiClient from './client';

/**
 * 수주(Order) 관련 백엔드 API 호출 모듈
 */
export const orderApi = {
  // 수주 목록 조회 (Fetch Join 적용된 API)
  getOrders: async () => {
    const res = await apiClient.get('/orders');
    return res.data;
  },
};
