import React from 'react';
import { ShieldX, ArrowLeft } from 'lucide-react';
import { useNavigate } from 'react-router-dom';

export default function NotFound401() {
  const navigate = useNavigate();

  return (
    <div style={{
      minHeight: '80vh',
      display: 'flex',
      flexDirection: 'column',
      alignItems: 'center',
      justifyContent: 'center',
      textAlign: 'center',
      padding: '24px'
    }}>
      <div style={{
        width: '80px',
        height: '80px',
        borderRadius: '50%',
        background: 'rgba(239, 68, 68, 0.15)',
        color: '#ef4444',
        display: 'flex',
        alignItems: 'center',
        justifyContent: 'center',
        marginBottom: '20px'
      }}>
        <ShieldX size={44} />
      </div>

      <h1 style={{ fontSize: '2rem', fontWeight: 900, color: '#fff', marginBottom: '8px' }}>
        401 - 접근 권한이 없습니다
      </h1>
      <p style={{ color: 'var(--text-muted)', fontSize: '0.95rem', maxWidth: '440px', marginBottom: '28px' }}>
        현재 로그인된 계정의 권한(Role)으로는 이 메뉴에 접근할 수 없습니다. 시스템 관리자에게 문의하세요.
      </p>

      <button
        onClick={() => navigate('/')}
        className="btn btn-primary"
        style={{ display: 'inline-flex', alignItems: 'center', gap: '8px' }}
      >
        <ArrowLeft size={16} /> 대시보드 홈으로 이동
      </button>
    </div>
  );
}
