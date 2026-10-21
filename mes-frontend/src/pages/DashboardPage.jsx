import React from 'react';
import { TrendingUp, Cpu, AlertTriangle, CheckCircle2, ArrowUpRight, BarChart2 } from 'lucide-react';

export default function DashboardPage() {
  const kpis = [
    { label: '금일 생산 계획 달성률', value: '89.4%', change: '+3.2%', icon: TrendingUp, color: '#3b82f6' },
    { label: '실시간 가동 설비', value: '14 / 16 대', change: '87.5% 가동률', icon: Cpu, color: '#10b981' },
    { label: '금일 신규 수주 건수', value: '38 건', change: '총 4,200 EA', icon: CheckCircle2, color: '#06b6d4' },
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

  const orders = [
    { no: 'ORD-20261021-001', customer: '현대정밀', item: 'SPINDLE-SHAFT-A', qty: 500, due: '2026-10-25', status: 'PRODUCING' },
    { no: 'ORD-20261021-002', customer: '한국항공기계', item: 'WING-BRACKET-02', qty: 120, due: '2026-10-28', status: 'READY' },
    { no: 'ORD-20261020-015', customer: '두산메카', item: 'GEAR-BOX-HOUSING', qty: 80, due: '2026-10-23', status: 'PRODUCING' },
    { no: 'ORD-20261020-009', customer: '삼성테크', item: 'VALVE-CORE-EX', qty: 1200, due: '2026-10-22', status: 'COMPLETED' },
  ];

  return (
    <div>
      {/* Title */}
      <div style={{ marginBottom: '24px', display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
        <div>
          <h1 style={{ fontSize: '1.6rem', fontWeight: 800, color: '#fff', letterSpacing: '-0.02em' }}>
            생산 실행 종합 모니터링 (Shopfloor Overview)
          </h1>
          <p style={{ fontSize: '0.875rem', color: 'var(--text-muted)', marginTop: '4px' }}>
            정밀 가공 및 조립 공정의 실시간 가동 현황과 부하율 분석 대시보드
          </p>
        </div>
        <button className="btn btn-primary">
          <BarChart2 size={16} /> 실시간 리포트 다운로드
        </button>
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
            <h2 style={{ fontSize: '1.1rem', fontWeight: 700, color: '#fff' }}>최근 수주 및 생산지시 현황</h2>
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
                  <td style={{ fontFamily: 'var(--font-mono)' }}>{o.qty.toLocaleString()} EA</td>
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
