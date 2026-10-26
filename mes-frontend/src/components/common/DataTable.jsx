import React from 'react';
import EmptyState from './EmptyState';

/**
 * [Generic Data-Driven Table]
 * 
 * - columns 설정 배열(common/itemColumns.jsx 등)과 data 배열만 넘기면 
 *   자동으로 렌더링되는 만능 재사용 테이블 UI 컴포넌트
 * - columns: [{ key, label, width, isMono, isBold, render }]
 */
export default function DataTable({
  columns = [],
  data = [],
  isLoading = false,
  emptyMessage,
  emptySubMessage
}) {
  if (isLoading) {
    return (
      <div style={{ padding: '40px', textAlign: 'center', color: 'var(--text-muted)' }}>
        <div className="pulse-dot green" style={{ display: 'inline-block', marginRight: '8px' }}></div>
        데이터를 불러오는 중입니다...
      </div>
    );
  }

  if (!data || data.length === 0) {
    return <EmptyState message={emptyMessage} subMessage={emptySubMessage} />;
  }

  return (
    <div style={{ overflowX: 'auto' }}>
      <table className="data-table">
        <thead>
          <tr>
            {columns.map((col) => (
              <th key={col.key} style={{ width: col.width || 'auto' }}>
                {col.label}
              </th>
            ))}
          </tr>
        </thead>
        <tbody>
          {data.map((row, rowIdx) => (
            <tr key={row.id || row.orderNo || row.itemCode || rowIdx}>
              {columns.map((col) => {
                const cellValue = row[col.key];
                return (
                  <td
                    key={col.key}
                    style={{
                      fontFamily: col.isMono ? 'var(--font-mono)' : 'inherit',
                      fontWeight: col.isBold ? 600 : 'normal',
                    }}
                  >
                    {col.render ? col.render(row) : (cellValue !== undefined && cellValue !== null ? cellValue : '-')}
                  </td>
                );
              })}
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  );
}
