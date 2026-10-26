import React from 'react';
import { ShieldAlert } from 'lucide-react';

const PAUSE_REASONS = [
  '설비 알람 및 고장',
  '원자재/소모품 대기',
  '치구/공구 셋업 교체',
  '도면 및 품질 검사',
  '식사 및 정기 휴식',
  '기타 현장 비가동'
];

export default function PauseReasonModal({ isOpen, onClose, onSelectReason }) {
  if (!isOpen) return null;

  return (
    <div style={{
      position: 'fixed',
      top: 0,
      left: 0,
      right: 0,
      bottom: 0,
      background: 'rgba(0,0,0,0.75)',
      backdropFilter: 'blur(8px)',
      display: 'flex',
      alignItems: 'center',
      justifyContent: 'center',
      zIndex: 99
    }}>
      <div style={{
        background: '#111827',
        border: '1px solid var(--border-color)',
        borderRadius: 'var(--radius-lg)',
        padding: '32px',
        width: '560px',
        boxShadow: '0 25px 50px -12px rgba(0,0,0,0.7)'
      }}>
        <h3 style={{ fontSize: '1.3rem', fontWeight: 800, marginBottom: '8px', display: 'flex', alignItems: 'center', gap: '8px' }}>
          <ShieldAlert color="#f59e0b" /> 비가동 / 일시정지 사유 선택
        </h3>
        <p style={{ fontSize: '0.85rem', color: 'var(--text-muted)', marginBottom: '24px' }}>
          정확한 설비 OEE 및 가동률 분석을 위해 정지 사유를 터치해 주세요.
        </p>

        <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: '12px', marginBottom: '24px' }}>
          {PAUSE_REASONS.map((reason) => (
            <button
              key={reason}
              onClick={() => onSelectReason(reason)}
              style={{
                padding: '16px',
                borderRadius: 'var(--radius-md)',
                background: 'rgba(255,255,255,0.05)',
                border: '1px solid var(--border-color)',
                color: '#fff',
                fontWeight: 700,
                fontSize: '1rem',
                cursor: 'pointer',
                textAlign: 'center'
              }}
            >
              {reason}
            </button>
          ))}
        </div>

        <button
          onClick={onClose}
          style={{
            width: '100%',
            padding: '12px',
            borderRadius: 'var(--radius-md)',
            background: 'transparent',
            border: '1px solid var(--border-color)',
            color: 'var(--text-muted)',
            fontWeight: 600,
            cursor: 'pointer'
          }}
        >
          닫기 (취소)
        </button>
      </div>
    </div>
  );
}
