import React from 'react';
import { TrendingUp, Cpu, CheckCircle2, AlertTriangle } from 'lucide-react';

export default function KpiCards({
  totalOrdersCount = 0,
  totalOrdersQty = 0,
  runningMachinesCount = 0,
  totalDefectQty = 0
}) {
  const kpis = [
    {
      label: '등록 수주 건수',
      value: `${totalOrdersCount} 건`,
      sub: totalOrdersCount > 0 ? 'H2 DB 집계' : '데이터 없음',
      icon: CheckCircle2,
      color: '#3b82f6'
    },
    {
      label: '총 생산 지시수량',
      value: `${totalOrdersQty.toLocaleString()} EA`,
      sub: '전체 수주 총량',
      icon: TrendingUp,
      color: '#06b6d4'
    },
    {
      label: '실시간 가동 설비',
      value: `${runningMachinesCount} 대`,
      sub: runningMachinesCount > 0 ? '가동 중' : '가동 설비 없음',
      icon: Cpu,
      color: '#10b981'
    },
    {
      label: '공정 불량 수량',
      value: `${totalDefectQty.toLocaleString()} EA`,
      sub: '누적 불량 집계',
      icon: AlertTriangle,
      color: '#f59e0b'
    },
  ];

  return (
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
            <div style={{ fontSize: '0.75rem', color: 'var(--text-dim)', fontWeight: 500 }}>
              {kpi.sub}
            </div>
          </div>
        );
      })}
    </div>
  );
}
