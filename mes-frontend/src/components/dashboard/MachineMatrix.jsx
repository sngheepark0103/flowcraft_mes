import React from 'react';
import EmptyState from '../common/EmptyState';

export default function MachineMatrix({ machines = [] }) {
  return (
    <div className="glass-panel" style={{ padding: '20px' }}>
      <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '16px' }}>
        <h2 style={{ fontSize: '1.1rem', fontWeight: 700, color: '#fff' }}>주요 설비 실시간 가동 매트릭스</h2>
        <span style={{ fontSize: '0.75rem', color: 'var(--text-dim)' }}>실시간 연동</span>
      </div>

      {machines.length === 0 ? (
        <EmptyState
          message="현재 가동 중인 설비 데이터가 없습니다."
          subMessage="POP 현장단말기에서 작업 착공을 시작하면 실시간 설비 가동 상태가 집계됩니다."
        />
      ) : (
        <div style={{ display: 'flex', flexDirection: 'column', gap: '12px' }}>
          {machines.map((m) => (
            <div key={m.id} style={{
              background: 'rgba(255,255,255,0.02)',
              border: '1px solid var(--border-color)',
              borderRadius: 'var(--radius-md)',
              padding: '12px 16px',
              display: 'flex',
              alignItems: 'center',
              justifyContent: 'space-between'
            }}>
              <div style={{ width: '180px' }}>
                <div style={{ fontWeight: 600, fontSize: '0.875rem', color: '#fff' }}>{m.name || m.machineCode}</div>
                <div style={{ fontSize: '0.75rem', color: 'var(--text-dim)' }}>{m.product || m.workOrderNo || '-'}</div>
              </div>

              <div style={{ flex: 1, margin: '0 24px' }}>
                <div style={{ display: 'flex', justifyContent: 'space-between', fontSize: '0.75rem', marginBottom: '6px' }}>
                  <span style={{ color: 'var(--text-muted)' }}>진척률</span>
                  <span style={{ color: '#fff', fontWeight: 600 }}>{m.progress || 0}%</span>
                </div>
                <div style={{ height: '6px', background: 'rgba(255,255,255,0.1)', borderRadius: '3px', overflow: 'hidden' }}>
                  <div style={{
                    height: '100%',
                    width: `${m.progress || 0}%`,
                    background: m.status === 'RUNNING' ? 'linear-gradient(90deg, #3b82f6, #06b6d4)' : 'linear-gradient(90deg, #f59e0b, #d97706)',
                    borderRadius: '3px',
                    transition: 'width 0.5s ease'
                  }} />
                </div>
              </div>

              <div style={{ width: '100px', textAlign: 'right' }}>
                {m.status === 'RUNNING' && <span className="badge badge-running"><span className="pulse-dot green"></span>가동 중</span>}
                {m.status === 'PAUSED' && <span className="badge badge-paused"><span className="pulse-dot amber"></span>일시정지</span>}
                {m.status === 'READY' && <span className="badge badge-ready">대기</span>}
                {m.status === 'DONE' && <span className="badge badge-running">완료</span>}
              </div>
            </div>
          ))}
        </div>
      )}
    </div>
  );
}
