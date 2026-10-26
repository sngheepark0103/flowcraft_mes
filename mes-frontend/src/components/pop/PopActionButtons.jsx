import React from 'react';
import { Play, Pause, CheckCircle } from 'lucide-react';

export default function PopActionButtons({
  status,
  isSubmitting,
  onStart,
  onResume,
  onOpenPauseModal,
  onOpenCompleteModal
}) {
  return (
    <div style={{
      display: 'grid',
      gridTemplateColumns: 'repeat(3, 1fr)',
      gap: '24px',
      flex: 1,
      minHeight: '220px'
    }}>
      {/* 1. START / RESUME Button */}
      {status === 'PAUSED' ? (
        <button
          onClick={onResume}
          id="btn-pop-resume"
          disabled={isSubmitting}
          style={{
            background: 'linear-gradient(135deg, #059669 0%, #10b981 100%)',
            color: '#fff',
            border: '2px solid #10b981',
            borderRadius: 'var(--radius-lg)',
            display: 'flex',
            flexDirection: 'column',
            alignItems: 'center',
            justifyContent: 'center',
            gap: '12px',
            cursor: 'pointer',
            boxShadow: '0 10px 30px rgba(16, 185, 129, 0.4)',
            transition: 'all 0.2s'
          }}
        >
          <Play size={44} fill="#fff" />
          <span style={{ fontSize: '1.6rem', fontWeight: 900 }}>작업 재개 (RESUME)</span>
          <span style={{ fontSize: '0.85rem', color: '#a7f3d0' }}>비가동 종료 및 가동 재개</span>
        </button>
      ) : (
        <button
          onClick={onStart}
          id="btn-pop-start"
          disabled={status === 'RUNNING' || isSubmitting}
          style={{
            background: status === 'RUNNING' ? 'rgba(16, 185, 129, 0.2)' : 'linear-gradient(135deg, #059669 0%, #10b981 100%)',
            color: '#fff',
            border: '2px solid #10b981',
            borderRadius: 'var(--radius-lg)',
            display: 'flex',
            flexDirection: 'column',
            alignItems: 'center',
            justifyContent: 'center',
            gap: '12px',
            cursor: status === 'RUNNING' ? 'default' : 'pointer',
            boxShadow: status === 'RUNNING' ? 'none' : '0 10px 30px rgba(16, 185, 129, 0.4)',
            transition: 'all 0.2s'
          }}
        >
          <Play size={44} fill="#fff" />
          <span style={{ fontSize: '1.6rem', fontWeight: 900 }}>작업 착공 (START)</span>
          <span style={{ fontSize: '0.85rem', color: '#a7f3d0' }}>설비 가동 시작 및 타이머 계측</span>
        </button>
      )}

      {/* 2. PAUSE Button */}
      <button
        onClick={onOpenPauseModal}
        id="btn-pop-pause"
        disabled={status !== 'RUNNING' || isSubmitting}
        style={{
          background: status !== 'RUNNING' ? 'rgba(245, 158, 11, 0.1)' : 'linear-gradient(135deg, #d97706 0%, #f59e0b 100%)',
          color: '#fff',
          border: '2px solid #f59e0b',
          borderRadius: 'var(--radius-lg)',
          display: 'flex',
          flexDirection: 'column',
          alignItems: 'center',
          justifyContent: 'center',
          gap: '12px',
          cursor: status !== 'RUNNING' ? 'not-allowed' : 'pointer',
          opacity: status !== 'RUNNING' ? 0.4 : 1,
          boxShadow: status === 'RUNNING' ? '0 10px 30px rgba(245, 158, 11, 0.4)' : 'none',
          transition: 'all 0.2s'
        }}
      >
        <Pause size={44} fill="#fff" />
        <span style={{ fontSize: '1.6rem', fontWeight: 900 }}>일시 정지 (PAUSE)</span>
        <span style={{ fontSize: '0.85rem', color: '#fde68a' }}>비가동 사유 등록 (설비/자재/식사)</span>
      </button>

      {/* 3. COMPLETE Button */}
      <button
        onClick={onOpenCompleteModal}
        id="btn-pop-complete"
        disabled={isSubmitting}
        style={{
          background: 'linear-gradient(135deg, #1d4ed8 0%, #3b82f6 100%)',
          color: '#fff',
          border: '2px solid #3b82f6',
          borderRadius: 'var(--radius-lg)',
          display: 'flex',
          flexDirection: 'column',
          alignItems: 'center',
          justifyContent: 'center',
          gap: '12px',
          cursor: 'pointer',
          boxShadow: '0 10px 30px rgba(59, 130, 246, 0.4)',
          transition: 'all 0.2s'
        }}
      >
        <CheckCircle size={44} />
        <span style={{ fontSize: '1.6rem', fontWeight: 900 }}>작업 완료 (COMPLETE)</span>
        <span style={{ fontSize: '0.85rem', color: '#bfdbfe' }}>최종 실적 집계 및 창고 자동 입고</span>
      </button>
    </div>
  );
}
