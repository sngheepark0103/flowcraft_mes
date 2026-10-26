import React from 'react';
import { Inbox } from 'lucide-react';

/**
 * [EmptyState - 데이터 없음 안내 공통 UI]
 */
export default function EmptyState({
  message = '조회된 데이터가 없습니다.', // =은 기본값을 지정한다는 뜻이다. 만약 이 컴포넌트를 사용할 때 message 값을 전달해주지 않으면 '조회된 데이터가 없습니다.' 가 기본값으로 표시된다.
  subMessage = '새로운 항목을 등록하거나 백엔드 서버 연결 상태를 확인하세요.'
}) {
  return (
    <div style={{
      padding: '48px 24px',
      textAlign: 'center',
      display: 'flex',
      flexDirection: 'column',
      alignItems: 'center',
      justifyContent: 'center',
      color: 'var(--text-muted)'
    }}>
      <div style={{
        width: '56px',
        height: '56px',
        borderRadius: '50%',
        background: 'rgba(255, 255, 255, 0.03)',
        display: 'flex',
        alignItems: 'center',
        justifyContent: 'center',
        marginBottom: '12px',
        color: 'var(--text-dim)'
      }}>
        <Inbox size={28} />
      </div>
      <div style={{ fontWeight: 600, fontSize: '0.95rem', color: '#fff', marginBottom: '4px' }}>
        {message}
      </div>
      <div style={{ fontSize: '0.8rem', color: 'var(--text-dim)', maxWidth: '400px' }}>
        {subMessage}
      </div>
    </div>
  );
}
