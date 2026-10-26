import React, { useState, useEffect } from 'react';
import { BarChart2, RefreshCw, Server } from 'lucide-react';
// import { orderApi, popApi } from '../../service';
import KpiCards from '../../components/dashboard/KpiCards';
import MachineMatrix from '../../components/dashboard/MachineMatrix';
import ActiveOrderTable from '../../components/dashboard/ActiveOrderTable';

export default function DashboardView() {
  const [orders, setOrders] = useState([]); // 하드코딩 없음: 빈 배열
  const [machines, setMachines] = useState([]); // 하드코딩 없음: 빈 배열
  const [backendConnected, setBackendConnected] = useState(false);
  const [isLoading, setIsLoading] = useState(false);

  // 백엔드 Spring Boot 수주 및 POP 가동 데이터 실시간 조회
  const fetchData = async () => {
    setIsLoading(true);
    try {
      const [ordersData, executionsData] = await Promise.all([
        orderApi.getOrders().catch(() => []),
        popApi.getAllExecutions().catch(() => []),
      ]);

      if (Array.isArray(ordersData)) {
        setOrders(ordersData);
      }

      if (Array.isArray(executionsData) && executionsData.length > 0) {
        // 백엔드 WorkExecution 데이터를 설비 상태 카드로 매핑
        const mappedMachines = executionsData.map((exec) => ({
          id: `M-${exec.id}`,
          name: exec.machineCode || '설비',
          product: exec.workOrderNo || '작업지시',
          status: exec.status || 'READY',
          progress: exec.status === 'DONE' ? 100 : exec.status === 'RUNNING' ? 50 : 0,
        }));
        setMachines(mappedMachines);
      } else {
        setMachines([]);
      }

      setBackendConnected(true);
    } catch {
      setBackendConnected(false);
      setOrders([]);
      setMachines([]);
    } finally {
      setIsLoading(false);
    }
  };

  useEffect(() => {
    fetchData();
  }, []);

  const totalOrdersCount = orders.length;
  const totalOrdersQty = orders.reduce((sum, o) => sum + (Number(o.orderQty) || 0), 0);
  const runningMachinesCount = machines.filter((m) => m.status === 'RUNNING').length;

  return (
    <div>
      {/* Title & Connection Status */}
      <div style={{ marginBottom: '24px', display: 'flex', justifyContent: 'space-between', alignItems: 'center', flexWrap: 'wrap', gap: '12px' }}>
        <div>
          <div style={{ display: 'flex', alignItems: 'center', gap: '10px' }}>
            <h1 style={{ fontSize: '1.6rem', fontWeight: 800, color: '#fff', letterSpacing: '-0.02em' }}>
              생산 실행 종합 모니터링 (Shopfloor Overview)
            </h1>
            <div style={{
              display: 'inline-flex',
              alignItems: 'center',
              gap: '6px',
              padding: '4px 10px',
              borderRadius: '20px',
              fontSize: '0.75rem',
              fontWeight: 600,
              background: backendConnected ? 'rgba(16, 185, 129, 0.15)' : 'rgba(239, 68, 68, 0.15)',
              border: `1px solid ${backendConnected ? '#10b981' : '#ef4444'}`,
              color: backendConnected ? '#34d399' : '#f87171',
            }}>
              <Server size={12} />
              {backendConnected ? 'Spring Boot 3 (H2 DB) 연동됨' : '백엔드 오프라인 (대기)'}
            </div>
          </div>
          <p style={{ fontSize: '0.875rem', color: 'var(--text-muted)', marginTop: '4px' }}>
            실시간 수주 및 설비 가동 현황 종합 관제 대시보드
          </p>
        </div>

        <div style={{ display: 'flex', gap: '8px' }}>
          <button className="btn btn-secondary" onClick={fetchData} disabled={isLoading} style={{ display: 'inline-flex', alignItems: 'center', gap: '6px' }}>
            <RefreshCw size={14} className={isLoading ? 'spin' : ''} />
            {isLoading ? '동기화 중...' : '데이터 새로고침'}
          </button>
          <button className="btn btn-primary" style={{ display: 'inline-flex', alignItems: 'center', gap: '6px' }}>
            <BarChart2 size={16} /> 실시간 리포트 다운로드
          </button>
        </div>
      </div>

      {/* 1. 상단 요약 KPI 카드 (실제 데이터 집계) */}
      <KpiCards
        totalOrdersCount={totalOrdersCount}
        totalOrdersQty={totalOrdersQty}
        runningMachinesCount={runningMachinesCount}
      />

      {/* 2. 메인 그리드: 설비 가동 매트릭스 & 활성 수주 테이블 */}
      <div style={{ display: 'grid', gridTemplateColumns: '1.4fr 1fr', gap: '24px' }}>
        <MachineMatrix machines={machines} />
        <ActiveOrderTable orders={orders} isLoading={isLoading} backendConnected={backendConnected} />
      </div>
    </div>
  );
}
