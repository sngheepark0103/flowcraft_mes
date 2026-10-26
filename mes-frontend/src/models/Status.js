/**
 * 생산 및 공정 실적 상태 상수
 * 백엔드 WorkExecution.ExecutionStatus 와 1:1 매핑
 */
export const ExecutionStatus = {
  READY: 'READY',       // 착공 대기
  RUNNING: 'RUNNING',   // 정상 가동 중
  PAUSED: 'PAUSED',     // 일시정지 (비가동)
  DONE: 'DONE',         // 생산 완료
};

export const ExecutionStatusLabels = {
  [ExecutionStatus.READY]: '착공 대기',
  [ExecutionStatus.RUNNING]: '정상 가동 중',
  [ExecutionStatus.PAUSED]: '일시정지 (비가동)',
  [ExecutionStatus.DONE]: '생산 완료',
};
