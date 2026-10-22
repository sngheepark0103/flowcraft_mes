import React, { useState, useEffect } from 'react';
import { TrendingUp, Cpu, AlertTriangle, CheckCircle2, ArrowUpRight, BarChart2, RefreshCw, Server } from 'lucide-react';
import { orderApi } from '../api';

const DEFAULT_ORDERS = [
  { no: 'ORD-20261021-001', customer: '현대정밀기계', item: '정밀 고속 스핀들 샤프트', qty: 500, due: '2026-10-28', status: 'PRODUCING' },
  { no: 'ORD-20261021-002', customer: '한국항공기계', item: '고압 배관 체결용 플랜지', qty: 120, due: '2026-10-28', status: 'READY' },
  { no: 'ORD-20261020-015', customer: '두산메카', item: '기어박스 알루미늄 하우징', qty: 80, due: '2026-10-23', status: 'PRODUCING' },
  { no: 'ORD-20261020-009', customer: '삼성테크', item: '밸브 코어 정밀 조립체', qty: 1200, due: '2026-10-22', status: 'COMPLETED' },
];

export default function DashboardPage() {
  const [orders, setOrders] = useState(DEFAULT_ORDERS);
  const [backendConnected, setBackendConnected] = useState(false);
  const [isLoading, setIsLoading] = useState(false);

  const kpis = [
    { label: '금일 생산 계획 달성률', value: '89.4%', change: '+3.2%', icon: TrendingUp, color: '#3b82f6' },
    { label: '실시간 가동 설비', value: '14 / 16 대', change: '87.5% 가동률', icon: Cpu, color: '#10b981' },
    { label: '금일 신규 수주 건수', value: `${orders.length} 건`, change: `총 ${orders.reduce((sum, o) => sum + (Number(o.qty) || 0), 0).toLocaleString()} EA`, icon: CheckCircle2, color: '#06b6d4' },
    { label: '공정 불량률 (PPM)', value: '0.62%', change: '-0.15% 개선', icon: AlertTriangle, color: '#f59e0b' },
  ];

  const machines = [
    { id: 'M-01', name: 'CNC 선반 1호기', product: 'SHAFT-101', status: 'RUNNING', tact: '12 min', progress: 78 },
    { id: 'M-02', name: 'CNC 선반 2호기', product: 'FLANGE-204', status: 'PAUSED', tact: '18 min', progress: 45, reason: '치구 교체' },
    { id: 'M-03', name: '5축 머시닝센터 1호기', product: 'HOUSING-08', status: 'RUNNING', tact: '25 min', progress: 92 },
    { id: 'M-04', name: '정밀 연마기 1호기', product: 'PINION-55', status: 'RUNNING', tact: '8 min', progress: 64 },
    { id: 'M-05', name: '조립 라인 A', product: 'PUMP-ASSY-01', status: 'READY', tact: '30 min', progress: 0 },
    { id: 'M-06', name: '최종 검사 챔버', product: 'VALVE-BODY', status: 'RUNNING', tact: '5 min', progress: 85 },
  ];

  // 백엔드 Spring Boot 수주 데이터 조회
  const fetchOrders = async () => {
    setIsLoading(true);
    try {
      const data = await orderApi.getOrders();
      if (Array.isArray(data) && data.length > 0) {
        // 백엔드 엔티티 데이터를 화면 테이블 형태로 매핑
        const mapped = data.map((o) => ({
          no: o.orderNo || `ORD-${o.id}`,
          customer: o.customerName || '고객사',
          item: o.item ? o.item.itemName : '품목',
          qty: Number(o.orderQty) || 0,
          due: o.dueDate || '-',
          status: o.urgencyLevel >= 2 ? 'PRODUCING' : 'READY',
        }));
        // H2 DB 데이터와 기존 목업을 병합하거나 실제 DB 데이터 우선 표시
        setOrders(mapped);
        setBackendConnected(true);
      } else {
        setBackendConnected(true);
      }
    } catch {
      // 백엔드가 아직 켜지지 않았거나 통신 실패 시, graceful fallback으로 데모 모드 유지
      setBackendConnected(false);
    } finally {
      setIsLoading(false);
    }
  };

  useEffect(() => {
    fetchOrders();
  }, []);

  return (
    <div>
      {/* Title & Connection Status */}
      <div style={{ marginBottom: '24px', display: 'flex', justifyContent: 'space-between', alignItems: 'center', flexWrap: 'wrap', gap: '12px' }}>
        <div>
          <div style={{ display: 'flex', alignItems: 'center', gap: '10px' }}>
            <h1 style={{ fontSize: '1.6rem', fontWeight: 800, color: '#fff', letterSpacing: '-0.02em' }}>
              생산 실행 종합 모니터링 (Shopfloor Overview)
            </h1>
            {/* 백엔드 연동 상태 배지 */}
            <div style={{
              display: 'inline-flex',
              alignItems: 'center',
              gap: '6px',
              padding: '4px 10px',
              borderRadius: '20px',
              fontSize: '0.75rem',
              fontWeight: 600,
              background: backendConnected ? 'rgba(16, 185, 129, 0.15)' : 'rgba(245, 158, 11, 0.15)',
              border: `1px solid ${backendConnected ? '#10b981' : '#f59e0b'}`,
              color: backendConnected ? '#34d399' : '#fbbf24',
            }}>
              <Server size={12} />
              {backendConnected ? 'Spring Boot 3 (H2 DB) 연동됨' : '데모 모드 (백엔드 대기)'}
            </div>
          </div>
          <p style={{ fontSize: '0.875rem', color: 'var(--text-muted)', marginTop: '4px' }}>
            정밀 가공 및 조립 공정의 실시간 가동 현황과 부하율 분석 대시보드
          </p>
        </div>

        <div style={{ display: 'flex', gap: '8px' }}>
          <button className="btn btn-secondary" onClick={fetchOrders} disabled={isLoading} style={{ display: 'inline-flex', alignItems: 'center', gap: '6px' }}>
            <RefreshCw size={14} className={isLoading ? 'spin' : ''} />
            {isLoading ? '동기화 중...' : '데이터 새로고침'}
          </button>
          <button className="btn btn-primary" style={{ display: 'inline-flex', alignItems: 'center', gap: '6px' }}>
            <BarChart2 size={16} /> 실시간 리포트 다운로드
          </button>
        </div>
      </div>

      {/* KPI Cards */}
      <div style={{ display: 'grid', gridTemplateColumns: 'repeat(4, 1fr)', gap: '16px', marginBottom: '24px' }}>
        {kpis.map((kpi, idx) => {
          const Icon = kpi.icon;
          return (
            <div key={idx} className="glass-panel" style={{ padding: '20px' }}>
              <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'flex-start' }}>
                <span style={{ fontSize: '0.8rem', fontWeight: 600, color: 'var(--text-muted)' }}>{kpi.label}</span>
                <div style={{
                  padding: '8px',
                  borderRadius: '8px',
                  background: `${kpi.color}15`,
                  color: kpi.color
                }}>
                  <Icon size={18} />
                </div>
              </div>
              <div style={{ fontSize: '1.8rem', fontWeight: 800, color: '#fff', margin: '10px 0 4px', fontFamily: 'var(--font-mono)' }}>
                {kpi.value}
              </div>
              <div style={{ display: 'flex', alignItems: 'center', gap: '4px', fontSize: '0.75rem', color: kpi.color, fontWeight: 600 }}>
                <ArrowUpRight size={14} /> {kpi.change}
              </div>
            </div>
          );
        })}
      </div>

      {/* Main Grid: Machine Load & Active Orders */}
      <div style={{ display: 'grid', gridTemplateColumns: '1.4fr 1fr', gap: '24px' }}>
        {/* Machine Load Matrix */}
        <div className="glass-panel" style={{ padding: '20px' }}>
          <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '16px' }}>
            <h2 style={{ fontSize: '1.1rem', fontWeight: 700, color: '#fff' }}>주요 설비 실시간 가동 매트릭스</h2>
            <span style={{ fontSize: '0.75rem', color: 'var(--text-dim)' }}>5초 단위 자동 갱신</span>
          </div>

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
                  <div style={{ fontWeight: 600, fontSize: '0.875rem', color: '#fff' }}>{m.name}</div>
                  <div style={{ fontSize: '0.75rem', color: 'var(--text-dim)' }}>{m.product}</div>
                </div>

                <div style={{ flex: 1, margin: '0 24px' }}>
                  <div style={{ display: 'flex', justifyContent: 'space-between', fontSize: '0.75rem', marginBottom: '6px' }}>
                    <span style={{ color: 'var(--text-muted)' }}>진척률</span>
                    <span style={{ color: '#fff', fontWeight: 600 }}>{m.progress}%</span>
                  </div>
                  <div style={{ height: '6px', background: 'rgba(255,255,255,0.1)', borderRadius: '3px', overflow: 'hidden' }}>
                    <div style={{
                      height: '100%',
                      width: `${m.progress}%`,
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
                </div>
              </div>
            ))}
          </div>
        </div>

        {/* Orders Table */}
        <div className="glass-panel" style={{ padding: '20px' }}>
          <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '16px' }}>
            <h2 style={{ fontSize: '1.1rem', fontWeight: 700, color: '#fff' }}>
              수주 및 생산지시 현황
            </h2>
            <span style={{ fontSize: '0.75rem', color: backendConnected ? '#10b981' : 'var(--text-dim)' }}>
              {backendConnected ? 'H2 DB 동기화 완료' : '로컬 모드'}
            </span>
          </div>

          <table className="data-table">
            <thead>
              <tr>
                <th>수주번호</th>
                <th>품목명</th>
                <th>수량</th>
                <th>상태</th>
              </tr>
            </thead>
            <tbody>
              {orders.map((o) => (
                <tr key={o.no}>
                  <td style={{ fontFamily: 'var(--font-mono)', fontSize: '0.8rem' }}>{o.no}</td>
                  <td style={{ fontWeight: 600 }}>{o.item}</td>
                  <td style={{ fontFamily: 'var(--font-mono)' }}>{Number(o.qty).toLocaleString()} EA</td>
                  <td>
                    {o.status === 'PRODUCING' && <span className="badge badge-running">생산중</span>}
                    {o.status === 'READY' && <span className="badge badge-ready">지시대기</span>}
                    {o.status === 'COMPLETED' && <span className="badge badge-running">완료</span>}
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      </div>
    </div>
  );
}
