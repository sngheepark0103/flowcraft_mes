import React, { useState } from 'react';
import { Search, GitBranch, ShieldCheck, Cpu, User, Calendar, Factory, FileText } from 'lucide-react';
//import { popApi } from '../../service';
import EmptyState from '../../components/common/EmptyState';

export default function LotTraceView() {
  const [searchLot, setSearchLot] = useState('');
  const [lotData, setLotData] = useState(null); // 하드코딩 제거: 초기 null
  const [isSearching, setIsSearching] = useState(false);
  const [hasSearched, setHasSearched] = useState(false);

  // LOT 이력 역추적 검색 (백엔드 실적 데이터 연계)
  const handleSearch = async (e) => {
    if (e) e.preventDefault();
    if (!searchLot.trim()) return;

    setIsSearching(true);
    setHasSearched(true);
    try {
      // 백엔드 실적에서 해당 번호(workOrderNo 또는 LOT)와 일치하는 데이터 조회
      const executions = await popApi.getAllExecutions();
      const matched = Array.isArray(executions)
        ? executions.find(
          (exec) =>
            (exec.workOrderNo && exec.workOrderNo.toLowerCase().includes(searchLot.trim().toLowerCase())) ||
            (exec.workerId && exec.workerId.toLowerCase().includes(searchLot.trim().toLowerCase()))
        )
        : null;

      if (matched) {
        setLotData({
          lotNo: `LOT-${matched.workOrderNo}`,
          workOrderNo: matched.workOrderNo,
          itemCode: 'SPINDLE-SHAFT-200',
          itemName: '정밀 고속 스핀들 샤프트',
          goodQty: Number(matched.goodQty || 0),
          defectQty: Number(matched.defectQty || 0),
          status: matched.status,
          machineCode: matched.machineCode,
          workerName: matched.workerName,
          startAt: matched.startAt || matched.createdAt,
          endAt: matched.endAt,
        });
      } else {
        setLotData(null);
      }
    } catch {
      setLotData(null);
    } finally {
      setIsSearching(false);
    }
  };

  return (
    <div>
      <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '24px' }}>
        <div>
          <h1 style={{ fontSize: '1.6rem', fontWeight: 800, color: '#fff' }}>
            LOT 이력 추적성 관리 (Traceability Management)
          </h1>
          <p style={{ fontSize: '0.875rem', color: 'var(--text-muted)', marginTop: '4px' }}>
            제조 LOT 번호 또는 작업지시 번호로 투입 설비, 작업자, 공정 실적을 100% 역추적합니다.
          </p>
        </div>
      </div>

      {/* LOT Search Bar */}
      <form onSubmit={handleSearch} className="glass-panel" style={{ padding: '20px', marginBottom: '24px' }}>
        <div style={{ display: 'flex', gap: '12px', alignItems: 'center' }}>
          <div style={{ position: 'relative', flex: 1 }}>
            <Search size={18} style={{ position: 'absolute', left: '14px', top: '50%', transform: 'translateY(-50%)', color: '#38bdf8' }} />
            <input
              type="text"
              placeholder="추적할 작업지시서 번호 또는 LOT 번호를 입력하세요 (예: WO-20261021-008)"
              value={searchLot}
              onChange={(e) => setSearchLot(e.target.value)}
              style={{
                width: '100%',
                padding: '12px 14px 12px 42px',
                borderRadius: 'var(--radius-md)',
                background: 'rgba(255, 255, 255, 0.05)',
                border: '1px solid var(--border-color)',
                color: '#fff',
                fontSize: '1rem',
                fontFamily: 'var(--font-mono)',
                outline: 'none',
              }}
            />
          </div>
          <button type="submit" className="btn btn-primary" disabled={isSearching} style={{ padding: '12px 24px' }}>
            <GitBranch size={16} /> {isSearching ? '조회 중...' : '계통 역추적 조회'}
          </button>
        </div>
      </form>

      {/* 조회 결과 영역 */}
      {!hasSearched ? (
        <EmptyState
          message="추적할 LOT 번호를 입력해 주세요."
          subMessage="상단 검색창에 작업지시 번호(예: WO-20261021-008)를 입력하고 [조회]를 누르면 실시간 공정 이력이 표시됩니다."
        />
      ) : !lotData ? (
        <EmptyState
          message={`'${searchLot}' 에 해당하는 제조 LOT 이력을 찾을 수 없습니다.`}
          subMessage="입력한 번호가 정확한지 확인하거나 POP 현장단말기에서 작업을 착공해 실적을 생성하세요."
        />
      ) : (
        <div>
          {/* LOT 기본 정보 카드 */}
          <div style={{ display: 'grid', gridTemplateColumns: '1.2fr 1.8fr', gap: '24px', marginBottom: '24px' }}>
            <div className="glass-panel" style={{ padding: '24px' }}>
              <div style={{ fontSize: '0.8rem', color: 'var(--text-dim)', textTransform: 'uppercase', letterSpacing: '0.05em' }}>
                조회된 제조 LOT 기본 정보
              </div>
              <div style={{ fontSize: '1.5rem', fontWeight: 900, color: '#38bdf8', margin: '8px 0 16px', fontFamily: 'var(--font-mono)' }}>
                {lotData.lotNo}
              </div>

              <div style={{ display: 'flex', flexDirection: 'column', gap: '12px', fontSize: '0.875rem' }}>
                <div style={{ display: 'flex', justifyContent: 'space-between', borderBottom: '1px solid var(--border-color)', paddingBottom: '8px' }}>
                  <span style={{ color: 'var(--text-muted)' }}>작업지시서 번호</span>
                  <span style={{ fontFamily: 'var(--font-mono)', fontWeight: 600 }}>{lotData.workOrderNo}</span>
                </div>
                <div style={{ display: 'flex', justifyContent: 'space-between', borderBottom: '1px solid var(--border-color)', paddingBottom: '8px' }}>
                  <span style={{ color: 'var(--text-muted)' }}>양품 수량</span>
                  <span style={{ fontFamily: 'var(--font-mono)', fontWeight: 700, color: '#34d399' }}>{lotData.goodQty} EA</span>
                </div>
                <div style={{ display: 'flex', justifyContent: 'space-between', borderBottom: '1px solid var(--border-color)', paddingBottom: '8px' }}>
                  <span style={{ color: 'var(--text-muted)' }}>불량 수량</span>
                  <span style={{ fontFamily: 'var(--font-mono)', fontWeight: 700, color: '#f87171' }}>{lotData.defectQty} EA</span>
                </div>
                <div style={{ display: 'flex', justifyContent: 'space-between' }}>
                  <span style={{ color: 'var(--text-muted)' }}>현재 진행 상태</span>
                  <span className="badge badge-running">{lotData.status}</span>
                </div>
              </div>
            </div>

            {/* 투입 설비 및 작업자 실적 */}
            <div className="glass-panel" style={{ padding: '24px' }}>
              <div style={{ display: 'flex', alignItems: 'center', gap: '8px', marginBottom: '16px' }}>
                <Factory size={20} color="#10b981" />
                <h2 style={{ fontSize: '1.1rem', fontWeight: 700, color: '#fff' }}>실시간 투입 설비 및 작업자 이력</h2>
              </div>

              <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: '16px' }}>
                <div style={{ background: 'rgba(255,255,255,0.02)', padding: '16px', borderRadius: '8px', border: '1px solid var(--border-color)' }}>
                  <div style={{ fontSize: '0.75rem', color: 'var(--text-dim)', display: 'flex', alignItems: 'center', gap: '4px' }}>
                    <Cpu size={14} /> 투입 설비 코드
                  </div>
                  <div style={{ fontWeight: 700, fontSize: '1.1rem', marginTop: '6px', fontFamily: 'var(--font-mono)', color: '#38bdf8' }}>
                    {lotData.machineCode}
                  </div>
                </div>

                <div style={{ background: 'rgba(255,255,255,0.02)', padding: '16px', borderRadius: '8px', border: '1px solid var(--border-color)' }}>
                  <div style={{ fontSize: '0.75rem', color: 'var(--text-dim)', display: 'flex', alignItems: 'center', gap: '4px' }}>
                    <User size={14} /> 담당 작업자
                  </div>
                  <div style={{ fontWeight: 700, fontSize: '1.1rem', marginTop: '6px' }}>
                    {lotData.workerName}
                  </div>
                </div>
              </div>

              <div style={{ marginTop: '16px', background: 'rgba(255,255,255,0.02)', padding: '12px 16px', borderRadius: '8px', border: '1px solid var(--border-color)', fontSize: '0.8rem', color: 'var(--text-muted)', display: 'flex', gap: '16px' }}>
                <span>착공 시간: {lotData.startAt || '-'}</span>
                <span>완료 시간: {lotData.endAt || '진행중'}</span>
              </div>
            </div>
          </div>
        </div>
      )}
    </div>
  );
}
