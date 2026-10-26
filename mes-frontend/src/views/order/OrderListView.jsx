import React, { useState, useEffect } from 'react';
import { Plus, Search, RefreshCw, Layers } from 'lucide-react';
// import { orderApi } from '../../service';
import { orderColumns } from '../../common/orderColumns';
import DataTable from '../../components/common/DataTable';

export default function OrderListView() {
  const [orders, setOrders] = useState([]); // 하드코딩 제거: 빈 배열에서 시작
  const [searchTerm, setSearchTerm] = useState('');
  const [isLoading, setIsLoading] = useState(false);
  const [backendConnected, setBackendConnected] = useState(false);

  const fetchOrders = async () => {
    setIsLoading(true);
    try {
      const data = await orderApi.getOrders();
      if (Array.isArray(data)) {
        setOrders(data);
        setBackendConnected(true);
      }
    } catch {
      setBackendConnected(false);
      setOrders([]);
    } finally {
      setIsLoading(false);
    }
  };

  useEffect(() => {
    fetchOrders();
  }, []);

  const filtered = orders.filter((o) => {
    const no = o.orderNo || '';
    const cust = o.customerName || '';
    const item = o.item?.itemName || '';
    const term = searchTerm.toLowerCase();
    return no.toLowerCase().includes(term) || cust.toLowerCase().includes(term) || item.toLowerCase().includes(term);
  });

  return (
    <div>
      {/* Title */}
      <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '24px' }}>
        <div>
          <div style={{ display: 'flex', alignItems: 'center', gap: '10px' }}>
            <h1 style={{ fontSize: '1.6rem', fontWeight: 800, color: '#fff' }}>
              영업 및 수주 관리 (Sales & Work Order)
            </h1>
            <span style={{
              fontSize: '0.75rem',
              padding: '3px 8px',
              borderRadius: '12px',
              fontWeight: 600,
              background: backendConnected ? 'rgba(16, 185, 129, 0.15)' : 'rgba(239, 68, 68, 0.15)',
              border: `1px solid ${backendConnected ? '#10b981' : '#ef4444'}`,
              color: backendConnected ? '#34d399' : '#f87171'
            }}>
              {backendConnected ? 'H2 DB 실시간 연동' : '백엔드 오프라인'}
            </span>
          </div>
          <p style={{ fontSize: '0.875rem', color: 'var(--text-muted)', marginTop: '4px' }}>
            고객사 발주 접수, 납기 일정 관리 및 공정별 작업지시서(Work Order) 발행
          </p>
        </div>
        <div style={{ display: 'flex', gap: '8px' }}>
          <button className="btn btn-secondary" onClick={fetchOrders} disabled={isLoading}>
            <RefreshCw size={14} className={isLoading ? 'spin' : ''} /> 새로고침
          </button>
          <button className="btn btn-primary">
            <Plus size={16} /> 신규 수주 등록
          </button>
        </div>
      </div>

      {/* Filter / Search Bar */}
      <div className="glass-panel" style={{ padding: '16px 20px', marginBottom: '20px', display: 'flex', gap: '16px', alignItems: 'center' }}>
        <div style={{ position: 'relative', flex: 1 }}>
          <Search size={16} style={{ position: 'absolute', left: '12px', top: '50%', transform: 'translateY(-50%)', color: 'var(--text-dim)' }} />
          <input
            type="text"
            placeholder="수주번호, 고객사명, 품목명으로 검색..."
            value={searchTerm}
            onChange={(e) => setSearchTerm(e.target.value)}
            style={{
              width: '100%',
              padding: '10px 12px 10px 38px',
              borderRadius: 'var(--radius-md)',
              background: 'rgba(255, 255, 255, 0.03)',
              border: '1px solid var(--border-color)',
              color: '#fff',
              fontSize: '0.9rem',
              outline: 'none',
            }}
          />
        </div>
        <div>
          <span className="badge badge-ready">등록된 수주 {filtered.length}건</span>
        </div>
      </div>

      {/* Generic Data-Driven Table (columns 설정 기반 테이블) */}
      <div className="glass-panel" style={{ padding: '20px' }}>
        <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '16px' }}>
          <h2 style={{ fontSize: '1.1rem', fontWeight: 700, color: '#fff', display: 'flex', alignItems: 'center', gap: '8px' }}>
            <Layers size={18} color="#38bdf8" /> 실시간 수주 목록
          </h2>
          <span style={{ fontSize: '0.75rem', color: 'var(--text-dim)' }}>Spring Boot JPA Fetch Join</span>
        </div>

        <DataTable
          columns={orderColumns}
          data={filtered}
          isLoading={isLoading}
          emptyMessage="등록된 수주 데이터가 없습니다."
          emptySubMessage="Spring Boot(8080) 백엔드가 실행 중인지 확인하거나 신규 수주를 등록하세요."
        />
      </div>
    </div>
  );
}
