import apiClient from './client';

/**
 * 품목 마스터(Item) 관련 백엔드 API 호출 모듈
 */
export const itemApi = {
  // 품목 마스터 전체 목록 조회
  getItems: async () => {
    const res = await apiClient.get('/items');
    return res.data;
  },
};
