import apiClient from './client';

/**
 * 현장 단말기(POP) 및 공정 실적(WorkExecution) 관련 백엔드 API 호출 모듈
 */
export const popApi = {
  // 전체 작업 실적 목록 조회
  getAllExecutions: async () => {
    const res = await apiClient.get('/pop/executions');
    return res.data;
  },

  // 가장 최근 작업 실적 조회
  getLatestExecution: async () => {
    const res = await apiClient.get('/pop/executions/latest');
    return res.data;
  },

  // 작업 착공/시작
  startWork: async (data = {}) => {
    const res = await apiClient.post('/pop/start', data);
    return res.data;
  },

  // 작업 일시정지
  pauseWork: async (reason = '') => {
    const res = await apiClient.post('/pop/pause', { reason });
    return res.data;
  },

  // 작업 재개
  resumeWork: async () => {
    const res = await apiClient.post('/pop/resume', {});
    return res.data;
  },

  // 작업 완료
  completeWork: async ({ goodQty, defectQty, defectReason }) => {
    const res = await apiClient.post('/pop/complete', {
      goodQty,
      defectQty,
      defectReason,
    });
    return res.data;
  },
};
