import React, { useState, useEffect } from 'react';
import { Play, Pause, CheckCircle, ArrowLeft, Clock, Check, ShieldAlert, Server, Plus, Minus } from 'lucide-react';
import { useNavigate } from 'react-router-dom';
import { popApi } from '../api';

export default function PopTerminalPage() {
  const navigate = useNavigate();
  const [status, setStatus] = useState('READY'); // READY, RUNNING, PAUSED, DONE
  const [elapsedSeconds, setElapsedSeconds] = useState(1450); // 시작 초
  const [goodQty, setGoodQty] = useState(42);
  const [defectQty, setDefectQty] = useState(1);
  const [showPauseModal, setShowPauseModal] = useState(false);
  const [pauseReason, setPauseReason] = useState('');
  const [showCompleteModal, setShowCompleteModal] = useState(false);
  const [backendConnected, setBackendConnected] = useState(false);
  const [isSubmitting, setIsSubmitting] = useState(false);

  // 백엔드에서 최신 작업 실적 동기화
  useEffect(() => {
    const loadLatestExecution = async () => {
      try {
        const execution = await popApi.getLatestExecution();
        if (execution) {
          setBackendConnected(true);
          if (execution.status) {
            setStatus(execution.status);
          }
          if (execution.goodQty) setGoodQty(Number(execution.goodQty));
          if (execution.defectQty) setDefectQty(Number(execution.defectQty));
        } else {
          setBackendConnected(true);
        }
      } catch {
        // 백엔드가 아직 실행 전이어도 데모 모드로 안전하게 유지
        setBackendConnected(false);
      }
    };
    loadLatestExecution();
  }, []);

  // 실시간 타이머
  useEffect(() => {
    let timer;
    if (status === 'RUNNING') {
      timer = setInterval(() => {
        setElapsedSeconds((prev) => prev + 1);
      }, 1000);
    }
    return () => clearInterval(timer);
  }, [status]);

  const formatTimer = (seconds) => {
    const h = Math.floor(seconds / 3600).toString().padStart(2, '0');
    const m = Math.floor((seconds % 3600) / 60).toString().padStart(2, '0');
    const s = (seconds % 60).toString().padStart(2, '0');
    return `${h}:${m}:${s}`;
  };

  // 작업 착공 (START)
  const handleStart = async () => {
    setIsSubmitting(true);
    try {
      await popApi.startWork({
        workOrderNo: 'WO-20261021-008',
        workerId: 'EMP-9612',
        workerName: '박승희 연구원',
        machineCode: 'CNC-LATHE-02',
      });
      setBackendConnected(true);
    } catch {
      // 로컬 데모 모드 폴백
    } finally {
      setStatus('RUNNING');
      setIsSubmitting(false);
    }
  };

  // 일시정지 (PAUSE)
  const handlePauseSelect = async (reason) => {
    setIsSubmitting(true);
    setPauseReason(reason);
    try {
      await popApi.pauseWork(reason);
      setBackendConnected(true);
    } catch {
      // 로컬 데모 모드 폴백
    } finally {
      setStatus('PAUSED');
      setShowPauseModal(false);
      setIsSubmitting(false);
    }
  };

  // 재개 (RESUME)
  const handleResume = async () => {
    setIsSubmitting(true);
    try {
      await popApi.resumeWork();
      setBackendConnected(true);
    } catch {
      // 로컬 데모 모드 폴백
    } finally {
      setStatus('RUNNING');
      setIsSubmitting(false);
    }
  };

  // 완료 (COMPLETE)
  const handleComplete = async () => {
    setIsSubmitting(true);
    try {
      await popApi.completeWork({
        goodQty,
        defectQty,
        defectReason: defectQty > 0 ? '치구 정밀도 편차' : null,
      });
      setBackendConnected(true);
    } catch {
      // 로컬 데모 모드 폴백
    } finally {
      setStatus('DONE');
      setShowCompleteModal(false);
      setIsSubmitting(false);
    }
  };

  return (
    <div style={{
      minHeight: '100vh',
      background: '#090d16',
      color: '#fff',
      display: 'flex',
      flexDirection: 'column',
      fontFamily: 'var(--font-sans)',
      padding: '24px'
    }}>
      {/* Top Header bar */}
      <div style={{
        display: 'flex',
        justifyContent: 'space-between',
        alignItems: 'center',
        background: 'rgba(17, 24, 39, 0.8)',
        backdropFilter: 'blur(16px)',
        border: '1px solid var(--border-color)',
        borderRadius: 'var(--radius-lg)',
        padding: '16px 24px',
        marginBottom: '20px'
      }}>
        <div style={{ display: 'flex', alignItems: 'center', gap: '16px' }}>
          <button
            onClick={() => navigate('/')}
            style={{
              background: 'rgba(255, 255, 255, 0.05)',
              border: '1px solid var(--border-color)',
              color: '#9ca3af',
              padding: '10px 16px',
              borderRadius: 'var(--radius-md)',
              display: 'flex',
              alignItems: 'center',
              gap: '8px',
              fontWeight: 600,
              fontSize: '0.85rem',
              cursor: 'pointer'
            }}
          >
            <ArrowLeft size={16} /> PC 관리자 화면
          </button>
          <div>
            <div style={{ fontSize: '1.2rem', fontWeight: 800 }}>
              현장 POP 단말기 (Shopfloor Terminal)
            </div>
            <div style={{ fontSize: '0.8rem', color: '#38bdf8' }}>
              LINE 01 - CNC 복합선반 02호기 | 가공공정
            </div>
          </div>
        </div>

        <div style={{ display: 'flex', alignItems: 'center', gap: '16px' }}>
          {/* 백엔드 연동 상태 */}
          <div style={{
            display: 'inline-flex',
            alignItems: 'center',
            gap: '6px',
            padding: '6px 12px',
            borderRadius: '20px',
            fontSize: '0.75rem',
            fontWeight: 600,
            background: backendConnected ? 'rgba(16, 185, 129, 0.15)' : 'rgba(245, 158, 11, 0.15)',
            border: `1px solid ${backendConnected ? '#10b981' : '#f59e0b'}`,
            color: backendConnected ? '#34d399' : '#fbbf24',
          }}>
            <Server size={12} />
            {backendConnected ? 'H2 DB 실시간 연동' : '데모 모드'}
          </div>

          <div style={{ textAlign: 'right' }}>
            <div style={{ fontSize: '0.75rem', color: 'var(--text-dim)' }}>담당 작업자</div>
            <div style={{ fontWeight: 700, fontSize: '0.95rem' }}>박승희 연구원 (EMP-9612)</div>
          </div>
          <div style={{
            padding: '8px 18px',
            borderRadius: 'var(--radius-full)',
            fontWeight: 800,
            fontSize: '0.9rem',
            letterSpacing: '0.05em',
            background: status === 'RUNNING' ? 'rgba(16, 185, 129, 0.2)' : status === 'PAUSED' ? 'rgba(245, 158, 11, 0.2)' : 'rgba(59, 130, 246, 0.2)',
            color: status === 'RUNNING' ? '#34d399' : status === 'PAUSED' ? '#fbbf24' : '#60a5fa',
            border: `1px solid ${status === 'RUNNING' ? '#10b981' : status === 'PAUSED' ? '#f59e0b' : '#3b82f6'}`
          }}>
            {status === 'READY' && '● 착공 대기 (READY)'}
            {status === 'RUNNING' && '● 정상 가동 중 (RUNNING)'}
            {status === 'PAUSED' && `▲ 일시정지 (${pauseReason || '비가동'})`}
            {status === 'DONE' && '✔ 생산 완료 (COMPLETED)'}
          </div>
        </div>
      </div>

      {/* Main Order Card */}
      <div style={{
        background: 'rgba(17, 24, 39, 0.7)',
        border: '1px solid var(--border-color)',
        borderRadius: 'var(--radius-lg)',
        padding: '24px 32px',
        marginBottom: '20px',
        display: 'grid',
        gridTemplateColumns: '1.5fr 1fr',
        gap: '32px'
      }}>
        {/* Left: Product & Specs */}
        <div>
          <div style={{ fontSize: '0.8rem', color: 'var(--text-dim)', textTransform: 'uppercase', letterSpacing: '0.05em' }}>
            현재 진행 중인 작업지시서 (Work Order)
          </div>
          <div style={{ fontSize: '1.8rem', fontWeight: 900, color: '#fff', margin: '6px 0 16px', fontFamily: 'var(--font-mono)' }}>
            WO-20261021-008
          </div>

          <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: '16px' }}>
            <div style={{ background: 'rgba(255,255,255,0.03)', padding: '12px 16px', borderRadius: '8px' }}>
              <div style={{ fontSize: '0.75rem', color: 'var(--text-muted)' }}>품목 코드 / 품명</div>
              <div style={{ fontWeight: 700, fontSize: '1rem', marginTop: '4px' }}>SPINDLE-SHAFT-200</div>
              <div style={{ fontSize: '0.8rem', color: '#9ca3af' }}>정밀 고속 스핀들 샤프트</div>
            </div>
            <div style={{ background: 'rgba(255,255,255,0.03)', padding: '12px 16px', borderRadius: '8px' }}>
              <div style={{ fontSize: '0.75rem', color: 'var(--text-muted)' }}>가공 규격 및 공수</div>
              <div style={{ fontWeight: 700, fontSize: '1rem', marginTop: '4px' }}>Ø35 x 240L (SCM440)</div>
              <div style={{ fontSize: '0.8rem', color: '#9ca3af' }}>표준공수: 12분/EA</div>
            </div>
          </div>
        </div>

        {/* Right: Quantities & Timer */}
        <div style={{ display: 'flex', flexDirection: 'column', justifyContent: 'space-between' }}>
          <div style={{ display: 'flex', justifyContent: 'space-around', background: 'rgba(0,0,0,0.3)', padding: '16px', borderRadius: '12px', border: '1px solid var(--border-color)' }}>
            <div style={{ textAlign: 'center' }}>
              <div style={{ fontSize: '0.75rem', color: 'var(--text-muted)' }}>지시 수량</div>
              <div style={{ fontSize: '1.6rem', fontWeight: 800, fontFamily: 'var(--font-mono)', color: '#93c5fd' }}>100</div>
            </div>
            <div style={{ width: '1px', background: 'var(--border-color)' }} />
            <div style={{ textAlign: 'center' }}>
              <div style={{ fontSize: '0.75rem', color: 'var(--text-muted)' }}>양품 실적 (Good)</div>
              <div style={{ display: 'flex', alignItems: 'center', justifyContent: 'center', gap: '8px' }}>
                <button
                  onClick={() => setGoodQty((q) => Math.max(0, q - 1))}
                  style={{ background: 'transparent', border: 'none', color: '#9ca3af', cursor: 'pointer' }}
                >
                  <Minus size={14} />
                </button>
                <div style={{ fontSize: '1.6rem', fontWeight: 800, fontFamily: 'var(--font-mono)', color: '#34d399' }}>{goodQty}</div>
                <button
                  onClick={() => setGoodQty((q) => q + 1)}
                  style={{ background: 'transparent', border: 'none', color: '#9ca3af', cursor: 'pointer' }}
                >
                  <Plus size={14} />
                </button>
              </div>
            </div>
            <div style={{ width: '1px', background: 'var(--border-color)' }} />
            <div style={{ textAlign: 'center' }}>
              <div style={{ fontSize: '0.75rem', color: 'var(--text-muted)' }}>불량 수량 (Defect)</div>
              <div style={{ display: 'flex', alignItems: 'center', justifyContent: 'center', gap: '8px' }}>
                <button
                  onClick={() => setDefectQty((q) => Math.max(0, q - 1))}
                  style={{ background: 'transparent', border: 'none', color: '#9ca3af', cursor: 'pointer' }}
                >
                  <Minus size={14} />
                </button>
                <div style={{ fontSize: '1.6rem', fontWeight: 800, fontFamily: 'var(--font-mono)', color: '#f87171' }}>{defectQty}</div>
                <button
                  onClick={() => setDefectQty((q) => q + 1)}
                  style={{ background: 'transparent', border: 'none', color: '#9ca3af', cursor: 'pointer' }}
                >
                  <Plus size={14} />
                </button>
              </div>
            </div>
          </div>

          <div style={{ display: 'flex', alignItems: 'center', justifyContent: 'center', gap: '8px', marginTop: '12px', color: '#38bdf8', fontSize: '1.2rem', fontWeight: 700, fontFamily: 'var(--font-mono)' }}>
            <Clock size={20} /> 누적 가동 시간: {formatTimer(elapsedSeconds)}
          </div>
        </div>
      </div>

      {/* Big Action Buttons (Touch Screen Friendly) */}
      <div style={{
        display: 'grid',
        gridTemplateColumns: 'repeat(3, 1fr)',
        gap: '24px',
        flex: 1,
        minHeight: '220px'
      }}>
        {/* START / RESUME Button */}
        {status === 'PAUSED' ? (
          <button
            onClick={handleResume}
            id="btn-pop-resume"
            disabled={isSubmitting}
            style={{
              background: 'linear-gradient(135deg, #059669 0%, #10b981 100%)',
              color: '#fff',
              border: '2px solid #10b981',
              borderRadius: 'var(--radius-lg)',
              display: 'flex',
              flexDirection: 'column',
              alignItems: 'center',
              justifyContent: 'center',
              gap: '12px',
              cursor: 'pointer',
              boxShadow: '0 10px 30px rgba(16, 185, 129, 0.4)',
              transition: 'all 0.2s'
            }}
          >
            <Play size={44} fill="#fff" />
            <span style={{ fontSize: '1.6rem', fontWeight: 900 }}>작업 재개 (RESUME)</span>
            <span style={{ fontSize: '0.85rem', color: '#a7f3d0' }}>비가동 종료 및 가동 재개</span>
          </button>
        ) : (
          <button
            onClick={handleStart}
            id="btn-pop-start"
            disabled={status === 'RUNNING' || isSubmitting}
            style={{
              background: status === 'RUNNING' ? 'rgba(16, 185, 129, 0.2)' : 'linear-gradient(135deg, #059669 0%, #10b981 100%)',
              color: '#fff',
              border: '2px solid #10b981',
              borderRadius: 'var(--radius-lg)',
              display: 'flex',
              flexDirection: 'column',
              alignItems: 'center',
              justifyContent: 'center',
              gap: '12px',
              cursor: status === 'RUNNING' ? 'default' : 'pointer',
              boxShadow: status === 'RUNNING' ? 'none' : '0 10px 30px rgba(16, 185, 129, 0.4)',
              transition: 'all 0.2s'
            }}
          >
            <Play size={44} fill="#fff" />
            <span style={{ fontSize: '1.6rem', fontWeight: 900 }}>작업 착공 (START)</span>
            <span style={{ fontSize: '0.85rem', color: '#a7f3d0' }}>설비 가동 시작 및 타이머 계측</span>
          </button>
        )}

        {/* PAUSE Button */}
        <button
          onClick={() => setShowPauseModal(true)}
          id="btn-pop-pause"
          disabled={status !== 'RUNNING' || isSubmitting}
          style={{
            background: status !== 'RUNNING' ? 'rgba(245, 158, 11, 0.1)' : 'linear-gradient(135deg, #d97706 0%, #f59e0b 100%)',
            color: '#fff',
            border: '2px solid #f59e0b',
            borderRadius: 'var(--radius-lg)',
            display: 'flex',
            flexDirection: 'column',
            alignItems: 'center',
            justifyContent: 'center',
            gap: '12px',
            cursor: status !== 'RUNNING' ? 'not-allowed' : 'pointer',
            opacity: status !== 'RUNNING' ? 0.4 : 1,
            boxShadow: status === 'RUNNING' ? '0 10px 30px rgba(245, 158, 11, 0.4)' : 'none',
            transition: 'all 0.2s'
          }}
        >
          <Pause size={44} fill="#fff" />
          <span style={{ fontSize: '1.6rem', fontWeight: 900 }}>일시 정지 (PAUSE)</span>
          <span style={{ fontSize: '0.85rem', color: '#fde68a' }}>비가동 사유 등록 (설비/자재/식사)</span>
        </button>

        {/* COMPLETE Button */}
        <button
          onClick={() => setShowCompleteModal(true)}
          id="btn-pop-complete"
          disabled={isSubmitting}
          style={{
            background: 'linear-gradient(135deg, #1d4ed8 0%, #3b82f6 100%)',
            color: '#fff',
            border: '2px solid #3b82f6',
            borderRadius: 'var(--radius-lg)',
            display: 'flex',
            flexDirection: 'column',
            alignItems: 'center',
            justifyContent: 'center',
            gap: '12px',
            cursor: 'pointer',
            boxShadow: '0 10px 30px rgba(59, 130, 246, 0.4)',
            transition: 'all 0.2s'
          }}
        >
          <CheckCircle size={44} />
          <span style={{ fontSize: '1.6rem', fontWeight: 900 }}>작업 완료 (COMPLETE)</span>
          <span style={{ fontSize: '0.85rem', color: '#bfdbfe' }}>최종 실적 집계 및 창고 자동 입고</span>
        </button>
      </div>

      {/* Pause Reason Modal */}
      {showPauseModal && (
        <div style={{
          position: 'fixed',
          top: 0,
          left: 0,
          right: 0,
          bottom: 0,
          background: 'rgba(0,0,0,0.75)',
          backdropFilter: 'blur(8px)',
          display: 'flex',
          alignItems: 'center',
          justifyContent: 'center',
          zIndex: 99
        }}>
          <div style={{
            background: '#111827',
            border: '1px solid var(--border-color)',
            borderRadius: 'var(--radius-lg)',
            padding: '32px',
            width: '560px',
            boxShadow: '0 25px 50px -12px rgba(0,0,0,0.7)'
          }}>
            <h3 style={{ fontSize: '1.3rem', fontWeight: 800, marginBottom: '8px', display: 'flex', alignItems: 'center', gap: '8px' }}>
              <ShieldAlert color="#f59e0b" /> 비가동 / 일시정지 사유 선택
            </h3>
            <p style={{ fontSize: '0.85rem', color: 'var(--text-muted)', marginBottom: '24px' }}>
              정확한 설비 OEE 및 가동률 분석을 위해 정지 사유를 터치해 주세요.
            </p>

            <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: '12px', marginBottom: '24px' }}>
              {[
                '설비 알람 및 고장',
                '원자재/소모품 대기',
                '치구/공구 셋업 교체',
                '도면 및 품질 검사',
                '식사 및 정기 휴식',
                '기타 현장 비가동'
              ].map((reason) => (
                <button
                  key={reason}
                  onClick={() => handlePauseSelect(reason)}
                  style={{
                    padding: '16px',
                    borderRadius: 'var(--radius-md)',
                    background: 'rgba(255,255,255,0.05)',
                    border: '1px solid var(--border-color)',
                    color: '#fff',
                    fontWeight: 700,
                    fontSize: '1rem',
                    cursor: 'pointer',
                    textAlign: 'center'
                  }}
                >
                  {reason}
                </button>
              ))}
            </div>

            <button
              onClick={() => setShowPauseModal(false)}
              style={{
                width: '100%',
                padding: '12px',
                borderRadius: 'var(--radius-md)',
                background: 'transparent',
                border: '1px solid var(--border-color)',
                color: 'var(--text-muted)',
                fontWeight: 600,
                cursor: 'pointer'
              }}
            >
              닫기 (취소)
            </button>
          </div>
        </div>
      )}

      {/* Complete Modal */}
      {showCompleteModal && (
        <div style={{
          position: 'fixed',
          top: 0,
          left: 0,
          right: 0,
          bottom: 0,
          background: 'rgba(0,0,0,0.75)',
          backdropFilter: 'blur(8px)',
          display: 'flex',
          alignItems: 'center',
          justifyContent: 'center',
          zIndex: 99
        }}>
          <div style={{
            background: '#111827',
            border: '1px solid var(--border-color)',
            borderRadius: 'var(--radius-lg)',
            padding: '32px',
            width: '500px',
            textAlign: 'center'
          }}>
            <div style={{
              width: '64px',
              height: '64px',
              borderRadius: '50%',
              background: 'rgba(16, 185, 129, 0.2)',
              color: '#34d399',
              display: 'flex',
              alignItems: 'center',
              justifyContent: 'center',
              margin: '0 auto 16px'
            }}>
              <Check size={36} />
            </div>
            <h3 style={{ fontSize: '1.4rem', fontWeight: 800, marginBottom: '8px' }}>공정 실적 등록 및 완료</h3>
            <p style={{ fontSize: '0.875rem', color: 'var(--text-muted)', marginBottom: '24px' }}>
              양품 <strong>{goodQty} EA</strong>, 불량 <strong>{defectQty} EA</strong>가 확정되며 완제품 재고에 즉시 자동 입고됩니다.
            </p>

            <div style={{ display: 'flex', gap: '12px' }}>
              <button
                onClick={() => setShowCompleteModal(false)}
                style={{
                  flex: 1,
                  padding: '14px',
                  borderRadius: 'var(--radius-md)',
                  background: 'rgba(255,255,255,0.05)',
                  border: '1px solid var(--border-color)',
                  color: '#fff',
                  fontWeight: 600,
                  cursor: 'pointer'
                }}
              >
                돌아가기
              </button>
              <button
                onClick={handleComplete}
                style={{
                  flex: 2,
                  padding: '14px',
                  borderRadius: 'var(--radius-md)',
                  background: 'linear-gradient(135deg, #10b981 0%, #059669 100%)',
                  border: 'none',
                  color: '#fff',
                  fontWeight: 700,
                  cursor: 'pointer'
                }}
              >
                최종 완료 및 입고 확인
              </button>
            </div>
          </div>
        </div>
      )}
    </div>
  );
}
