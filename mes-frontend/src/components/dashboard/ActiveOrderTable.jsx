import React from 'react';
import DataTable from '../common/DataTable';
import { orderColumns } from '../../common/orderColumns';

export default function ActiveOrderTable({ orders = [], isLoading = false, backendConnected = false }) {
  return (
    <div className="glass-panel" style={{ padding: '20px' }}>
      <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '16px' }}>
        <h2 style={{ fontSize: '1.1rem', fontWeight: 700, color: '#fff' }}>
          수주 및 생산지시 현황
        </h2>
        <span style={{ fontSize: '0.75rem', color: backendConnected ? '#10b981' : '#f87171' }}>
          {backendConnected ? 'H2 DB 동기화 완료' : '백엔드 오프라인'}
        </span>
      </div>

      <DataTable
        columns={orderColumns.slice(0, 4)} // 대시보드 요약용 4개 컬럼만
        data={orders}
        isLoading={isLoading}
        emptyMessage="수주 데이터가 없습니다."
        emptySubMessage="백엔드(8080) 연결 상태를 확인하세요."
      />
    </div>
  );
}
