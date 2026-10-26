import React, { useState, useEffect } from 'react';
import { Plus, Search, Layers, RefreshCw } from 'lucide-react';
import { itemColumns } from '../../common/itemColumns';
import DataTable from '../../components/common/DataTable';

export default function MasterDataView() {
  const [items, setItems] = useState([]); // 하드코딩 제거: 빈 배열 시작
  const [searchTerm, setSearchTerm] = useState('');
  const [isLoading, setIsLoading] = useState(false);
  const [backendConnected, setBackendConnected] = useState(false);

  const fetchItems = async () => {
    setIsLoading(true);
    try {
      const data = await itemApi.getItems();
      if (Array.isArray(data)) {
        setItems(data);
        setBackendConnected(true);
      }
    } catch {
      setBackendConnected(false);
      setItems([]);
    } finally {
      setIsLoading(false);
    }
  };

  useEffect(() => {
    fetchItems();
  }, []);

  const filtered = items.filter(
    (i) =>
      (i.itemName || '').toLowerCase().includes(searchTerm.toLowerCase()) ||
      (i.itemCode || '').toLowerCase().includes(searchTerm.toLowerCase())
  );

  return (
    <div>
      <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '24px' }}>
        <div>
          <div style={{ display: 'flex', alignItems: 'center', gap: '10px' }}>
            <h1 style={{ fontSize: '1.6rem', fontWeight: 800, color: '#fff' }}>
              기준정보 관리 (Master Data Management)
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
            품목 마스터(Item Master), 사양 규격, 안전재고 및 표준단가 관리
          </p>
        </div>
        <div style={{ display: 'flex', gap: '8px' }}>
          <button className="btn btn-secondary" onClick={fetchItems} disabled={isLoading}>
            <RefreshCw size={14} className={isLoading ? 'spin' : ''} /> 새로고침
          </button>
          <button className="btn btn-primary">
            <Plus size={16} /> 신규 품목 등록
          </button>
        </div>
      </div>

      {/* Filter / Search Bar */}
      <div className="glass-panel" style={{ padding: '16px 20px', marginBottom: '20px', display: 'flex', gap: '16px', alignItems: 'center' }}>
        <div style={{ position: 'relative', flex: 1 }}>
          <Search size={16} style={{ position: 'absolute', left: '12px', top: '50%', transform: 'translateY(-50%)', color: 'var(--text-dim)' }} />
          <input
            type="text"
            placeholder="품목코드 또는 품명으로 검색..."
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
          <span className="badge badge-ready">등록된 품목 {filtered.length}건</span>
        </div>
      </div>

      {/* Items Master Table */}
      <div className="glass-panel" style={{ padding: '20px' }}>
        <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '16px' }}>
          <h2 style={{ fontSize: '1.1rem', fontWeight: 700, color: '#fff', display: 'flex', alignItems: 'center', gap: '8px' }}>
            <Layers size={18} color="#38bdf8" /> 품목 마스터 리스트
          </h2>
          <span style={{ fontSize: '0.75rem', color: 'var(--text-dim)' }}>Spring Boot H2 DB 연동</span>
        </div>

        <DataTable
          columns={itemColumns}
          data={filtered}
          isLoading={isLoading}
          emptyMessage="등록된 품목 마스터가 없습니다."
          emptySubMessage="Spring Boot 백엔드가 가동 중인지 확인하거나 DataInitializer를 확인하세요."
        />
      </div>
    </div>
  );
}
