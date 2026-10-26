import React from 'react';
import { Check } from 'lucide-react';

export default function CompleteModal({ isOpen, onClose, onConfirm, goodQty, defectQty }) {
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
        width: '500px',
        textAlign: 'center'
      }}>
        <div style={{
          width: '64px',
          height: '64px',
          borderRadius: '50%',
          background: 'rgba(16, 185, 129, 0.2)',
          color: '#34d399',
          display: 'flex',
          alignItems: 'center',
          justifyContent: 'center',
          margin: '0 auto 16px'
        }}>
          <Check size={36} />
        </div>
        <h3 style={{ fontSize: '1.4rem', fontWeight: 800, marginBottom: '8px' }}>공정 실적 등록 및 완료</h3>
        <p style={{ fontSize: '0.875rem', color: 'var(--text-muted)', marginBottom: '24px' }}>
          양품 <strong>{goodQty} EA</strong>, 불량 <strong>{defectQty} EA</strong>가 확정되며 완제품 재고에 즉시 자동 입고됩니다.
        </p>

        <div style={{ display: 'flex', gap: '12px' }}>
          <button
            onClick={onClose}
            style={{
              flex: 1,
              padding: '14px',
              borderRadius: 'var(--radius-md)',
              background: 'rgba(255,255,255,0.05)',
              border: '1px solid var(--border-color)',
              color: '#fff',
              fontWeight: 600,
              cursor: 'pointer'
            }}
          >
            돌아가기
          </button>
          <button
            onClick={onConfirm}
            style={{
              flex: 2,
              padding: '14px',
              borderRadius: 'var(--radius-md)',
              background: 'linear-gradient(135deg, #10b981 0%, #059669 100%)',
              border: 'none',
              color: '#fff',
              fontWeight: 700,
              cursor: 'pointer'
            }}
          >
            최종 완료 및 입고 확인
          </button>
        </div>
      </div>
    </div>
  );
}
