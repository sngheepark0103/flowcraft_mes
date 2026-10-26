import React from 'react';
import { ArrowLeft, Server } from 'lucide-react';
import { useNavigate } from 'react-router-dom';

export default function PopHeader({ status, pauseReason, backendConnected, workerName = '박승희 연구원' }) {
  const navigate = useNavigate();

  return (
    <div style={{
      display: 'flex',
      justifyContent: 'space-between',
      alignItems: 'center',
      background: 'rgba(17, 24, 39, 0.8)',
      backdropFilter: 'blur(16px)',
      border: '1px solid var(--border-color)',
      borderRadius: 'var(--radius-lg)',
      padding: '16px 24px',
      marginBottom: '20px'
    }}>
      <div style={{ display: 'flex', alignItems: 'center', gap: '16px' }}>
        <button
          onClick={() => navigate('/')}
          style={{
            background: 'rgba(255, 255, 255, 0.05)',
            border: '1px solid var(--border-color)',
            color: '#9ca3af',
            padding: '10px 16px',
            borderRadius: 'var(--radius-md)',
            display: 'flex',
            alignItems: 'center',
            gap: '8px',
            fontWeight: 600,
            fontSize: '0.85rem',
            cursor: 'pointer'
          }}
        >
          <ArrowLeft size={16} /> PC 관리자 화면
        </button>
        <div>
          <div style={{ fontSize: '1.2rem', fontWeight: 800 }}>
            현장 POP 단말기 (Shopfloor Terminal)
          </div>
          <div style={{ fontSize: '0.8rem', color: '#38bdf8' }}>
            LINE 01 - CNC 복합선반 02호기 | 가공공정
          </div>
        </div>
      </div>

      <div style={{ display: 'flex', alignItems: 'center', gap: '16px' }}>
        <div style={{
          display: 'inline-flex',
          alignItems: 'center',
          gap: '6px',
          padding: '6px 12px',
          borderRadius: '20px',
          fontSize: '0.75rem',
          fontWeight: 600,
          background: backendConnected ? 'rgba(16, 185, 129, 0.15)' : 'rgba(239, 68, 68, 0.15)',
          border: `1px solid ${backendConnected ? '#10b981' : '#ef4444'}`,
          color: backendConnected ? '#34d399' : '#f87171',
        }}>
          <Server size={12} />
          {backendConnected ? 'H2 DB 실시간 연동' : '백엔드 서버 미연결'}
        </div>

        <div style={{ textAlign: 'right' }}>
          <div style={{ fontSize: '0.75rem', color: 'var(--text-dim)' }}>담당 작업자</div>
          <div style={{ fontWeight: 700, fontSize: '0.95rem' }}>{workerName}</div>
        </div>
        <div style={{
          padding: '8px 18px',
          borderRadius: 'var(--radius-full)',
          fontWeight: 800,
          fontSize: '0.9rem',
          letterSpacing: '0.05em',
          background: status === 'RUNNING' ? 'rgba(16, 185, 129, 0.2)' : status === 'PAUSED' ? 'rgba(245, 158, 11, 0.2)' : 'rgba(59, 130, 246, 0.2)',
          color: status === 'RUNNING' ? '#34d399' : status === 'PAUSED' ? '#fbbf24' : '#60a5fa',
          border: `1px solid ${status === 'RUNNING' ? '#10b981' : status === 'PAUSED' ? '#f59e0b' : '#3b82f6'}`
        }}>
          {status === 'READY' && '● 착공 대기 (READY)'}
          {status === 'RUNNING' && '● 정상 가동 중 (RUNNING)'}
          {status === 'PAUSED' && `▲ 일시정지 (${pauseReason || '비가동'})`}
          {status === 'DONE' && '✔ 생산 완료 (COMPLETED)'}
        </div>
      </div>
    </div>
  );
}
