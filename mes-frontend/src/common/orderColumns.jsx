import React from 'react';

/**
 * 수주 및 생산지시 테이블 컬럼 정의 (Data-Driven Schema)
 * 테이블 UI 수정 없이 이 컬럼 설정만 바꾸면 테이블에 자동 반영됩니다.
 */
export const orderColumns = [
  { key: 'orderNo', label: '수주번호', width: '180px', isMono: true },
  { key: 'customerName', label: '고객사', width: '140px' },
  { 
    key: 'itemName', 
    label: '품목명', 
    render: (row) => row.item ? row.item.itemName : (row.itemName || '-')
  },
  { 
    key: 'orderQty', 
    label: '주문수량', 
    width: '120px', 
    isMono: true,
    render: (row) => `${Number(row.orderQty || 0).toLocaleString()} EA` 
  },
  { key: 'dueDate', label: '납기일자', width: '130px', isMono: true },
  { 
    key: 'urgencyLevel', 
    label: '우선순위', 
    width: '100px',
    render: (row) => (
      row.urgencyLevel >= 2 ? (
        <span className="badge badge-paused">긴급</span>
      ) : (
        <span className="badge badge-ready">보통</span>
      )
    )
  },
];
