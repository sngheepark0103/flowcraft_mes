import React from 'react';
import { Clock, Plus, Minus, AlertCircle } from 'lucide-react';

export default function PopOrderCard({
  workOrderNo,
  itemCode,
  itemName,
  spec,
  orderQty = 0,
  goodQty = 0,
  defectQty = 0,
  setGoodQty,
  setDefectQty,
  elapsedSeconds = 0,
  formatTimer
}) {
  return (
    <div style={{
      background: 'rgba(17, 24, 39, 0.7)',
      border: '1px solid var(--border-color)',
      borderRadius: 'var(--radius-lg)',
      padding: '24px 32px',
      marginBottom: '20px',
      display: 'grid',
      gridTemplateColumns: '1.5fr 1fr',
      gap: '32px'
    }}>
      {/* Left: Product & Specs */}
      <div>
        <div style={{ fontSize: '0.8rem', color: 'var(--text-dim)', textTransform: 'uppercase', letterSpacing: '0.05em' }}>
          현재 배정된 작업지시 (Work Order)
        </div>
        <div style={{ fontSize: '1.8rem', fontWeight: 900, color: workOrderNo ? '#fff' : 'var(--text-dim)', margin: '6px 0 16px', fontFamily: 'var(--font-mono)' }}>
          {workOrderNo || '배정된 지시 없음 (대기)'}
        </div>

        <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: '16px' }}>
          <div style={{ background: 'rgba(255,255,255,0.03)', padding: '12px 16px', borderRadius: '8px' }}>
            <div style={{ fontSize: '0.75rem', color: 'var(--text-muted)' }}>품목 코드 / 품명</div>
            <div style={{ fontWeight: 700, fontSize: '1rem', marginTop: '4px' }}>{itemCode || '-'}</div>
            <div style={{ fontSize: '0.8rem', color: '#9ca3af' }}>{itemName || '등록된 품목 없음'}</div>
          </div>
          <div style={{ background: 'rgba(255,255,255,0.03)', padding: '12px 16px', borderRadius: '8px' }}>
            <div style={{ fontSize: '0.75rem', color: 'var(--text-muted)' }}>가공 규격 및 사양</div>
            <div style={{ fontWeight: 700, fontSize: '1rem', marginTop: '4px' }}>{spec || '-'}</div>
            <div style={{ fontSize: '0.8rem', color: '#9ca3af' }}>설비: CNC 복합선반 02호기</div>
          </div>
        </div>
      </div>

      {/* Right: Quantities & Timer */}
      <div style={{ display: 'flex', flexDirection: 'column', justifyContent: 'space-between' }}>
        <div style={{ display: 'flex', justifyContent: 'space-around', background: 'rgba(0,0,0,0.3)', padding: '16px', borderRadius: '12px', border: '1px solid var(--border-color)' }}>
          <div style={{ textAlign: 'center' }}>
            <div style={{ fontSize: '0.75rem', color: 'var(--text-muted)' }}>지시 수량</div>
            <div style={{ fontSize: '1.6rem', fontWeight: 800, fontFamily: 'var(--font-mono)', color: '#93c5fd' }}>
              {Number(orderQty).toLocaleString()}
            </div>
          </div>
          <div style={{ width: '1px', background: 'var(--border-color)' }} />
          <div style={{ textAlign: 'center' }}>
            <div style={{ fontSize: '0.75rem', color: 'var(--text-muted)' }}>양품 실적 (Good)</div>
            <div style={{ display: 'flex', alignItems: 'center', justifyContent: 'center', gap: '8px' }}>
              <button
                onClick={() => setGoodQty((q) => Math.max(0, q - 1))}
                style={{ background: 'transparent', border: 'none', color: '#9ca3af', cursor: 'pointer' }}
              >
                <Minus size={14} />
              </button>
              <div style={{ fontSize: '1.6rem', fontWeight: 800, fontFamily: 'var(--font-mono)', color: '#34d399' }}>{goodQty}</div>
              <button
                onClick={() => setGoodQty((q) => q + 1)}
                style={{ background: 'transparent', border: 'none', color: '#9ca3af', cursor: 'pointer' }}
              >
                <Plus size={14} />
              </button>
            </div>
          </div>
          <div style={{ width: '1px', background: 'var(--border-color)' }} />
          <div style={{ textAlign: 'center' }}>
            <div style={{ fontSize: '0.75rem', color: 'var(--text-muted)' }}>불량 수량 (Defect)</div>
            <div style={{ display: 'flex', alignItems: 'center', justifyContent: 'center', gap: '8px' }}>
              <button
                onClick={() => setDefectQty((q) => Math.max(0, q - 1))}
                style={{ background: 'transparent', border: 'none', color: '#9ca3af', cursor: 'pointer' }}
              >
                <Minus size={14} />
              </button>
              <div style={{ fontSize: '1.6rem', fontWeight: 800, fontFamily: 'var(--font-mono)', color: '#f87171' }}>{defectQty}</div>
              <button
                onClick={() => setDefectQty((q) => q + 1)}
                style={{ background: 'transparent', border: 'none', color: '#9ca3af', cursor: 'pointer' }}
              >
                <Plus size={14} />
              </button>
            </div>
          </div>
        </div>

        <div style={{ display: 'flex', alignItems: 'center', justifyContent: 'center', gap: '8px', marginTop: '12px', color: '#38bdf8', fontSize: '1.2rem', fontWeight: 700, fontFamily: 'var(--font-mono)' }}>
          <Clock size={20} /> 가동 경과 시간: {formatTimer(elapsedSeconds)}
        </div>
      </div>
    </div>
  );
}
