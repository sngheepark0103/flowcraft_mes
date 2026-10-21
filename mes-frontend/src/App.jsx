import React from 'react';
import { BrowserRouter, Routes, Route, Navigate } from 'react-router-dom';
import AdminLayout from './components/layout/AdminLayout';
import DashboardPage from './pages/DashboardPage';
import PopTerminalPage from './pages/PopTerminalPage';

function PlaceholderPage({ title, desc }) {
  return (
    <div className="glass-panel" style={{ padding: '32px' }}>
      <h2 style={{ fontSize: '1.4rem', fontWeight: 800, color: '#fff', marginBottom: '8px' }}>{title}</h2>
      <p style={{ color: 'var(--text-muted)', fontSize: '0.9rem' }}>{desc}</p>
    </div>
  );
}

export default function App() {
  return (
    <BrowserRouter>
      <Routes>
        {/* PC 관리자 라우트 */}
        <Route path="/" element={<AdminLayout><DashboardPage /></AdminLayout>} />
        <Route path="/orders" element={<AdminLayout><PlaceholderPage title="수주 및 생산지시 관리" desc="고객사 발주 접수, 엑셀 일괄 업로드 및 공정별 작업지시서 발행 화면입니다." /></AdminLayout>} />
        <Route path="/master" element={<AdminLayout><PlaceholderPage title="기준정보 관리 (Master Data)" desc="품목 마스터, 다단계 BOM 구조 및 공정 라우팅(표준공수) 정의 화면입니다." /></AdminLayout>} />
        <Route path="/inventory" element={<AdminLayout><PlaceholderPage title="재고 및 출하 관리" desc="창고별 가용 재고 현황 및 출하 시 트랜잭션 자동 차감/롤백 관리 화면입니다." /></AdminLayout>} />
        <Route path="/analytics" element={<AdminLayout><PlaceholderPage title="설비 부하율 및 OEE 분석" desc="설비 1일 가동가능시간 대비 잔여 지시공수 부하율 및 비가동 원인 분석 화면입니다." /></AdminLayout>} />

        {/* 현장 POP 단말기 (풀스크린 태블릿 최적화 라우트) */}
        <Route path="/pop" element={<PopTerminalPage />} />

        {/* Fallback */}
        <Route path="*" element={<Navigate to="/" replace />} />
      </Routes>
    </BrowserRouter>
  );
}
