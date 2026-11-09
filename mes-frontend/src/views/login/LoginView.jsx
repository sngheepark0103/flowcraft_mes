import React, { useState } from 'react';
import { useLocation, useNavigate, Navigate } from 'react-router-dom';
import { Lock, User, LogIn, Factory, AlertCircle, Loader2 } from 'lucide-react';
import useUserStore from '../../store/userStore';
import authService from '../../service/auth.service';
import styles from './LoginView.module.css';

// 1. 에러 상태코드에 따라 사용자에게 보여줄 친절한 메시지
const getLoginErrorMessage = (error) => {
  if (!error.response) {
    return '서버에 연결할 수 없습니다. 백엔드 서버(8080)가 켜져 있는지 확인해주세요.';
  }

  switch (error.response.status) {
    case 400:
      return '사번과 비밀번호를 모두 입력해주세요.';
    case 401:
      return '사번 또는 비밀번호가 올바르지 않습니다.';
    case 403:
      return '로그인이 허용되지 않았습니다. 관리자에게 문의해주세요.';
    case 429:
      return '로그인 시도가 너무 많습니다. 잠시 후 다시 시도해주세요.';
    default:
      return '로그인 처리 중 오류가 발생했습니다.';
  }
};

export default function LoginView() {
  const navigate = useNavigate();
  const location = useLocation();
  const setCurrentUser = useUserStore((state) => state.setCurrentUser);

  // 현재 로그인 및 세션 확인 상태 가져오기
  const authStatus = useUserStore((state) => state.authStatus);
  const currentUser = useUserStore((state) => state.user);

  // 이미 로그인된 상태에서 주소창에 /login을 치고 들어왔다면 즉시 튕겨내기
  if (authStatus === 'authenticated') {
    // 현장 작업자(ROLE_WORKER)면 /pop으로, 관리자면 메인(/)으로 튕겨냄
    const redirectPath = currentUser?.role === 'ROLE_WORKER' ? '/pop' : '/';
    return <Navigate to={redirectPath} replace />;
  }

  // 2. 초기 입력값은 빈 문자열로 시작 (보안 권장사항)
  const [workerId, setWorkerId] = useState('');
  const [password, setPassword] = useState('');
  const [isLoading, setIsLoading] = useState(false);
  const [errorMessage, setErrorMessage] = useState('');

  // 3. 로그인 버튼 눌렀을 때 실행되는 함수
  const handleLogin = async (e) => {
    e.preventDefault();
    if (isLoading) return; // 이미 로그인 중이면 중복 클릭 방지

    setErrorMessage('');
    setIsLoading(true);

    try {
      // 1) authService에게 진짜 로그인 요청 (백엔드와 통신)
      const user = await authService.login(workerId.trim(), password);

      // 2) 성공하면 Zustand 전역 스토어에 사용자 프로필 저장
      setCurrentUser({
        workerId: user.workerId,
        workerName: user.workerName,
        plantCode: user.plantCode,
        role: user.role,
      });

      // 3) 원래 가려던 페이지가 있으면 그곳으로, 없으면 메인 현황판('/')으로 이동
      const redirectPath = location.state?.from || '/';
      navigate(redirectPath, { replace: true });
    } catch (error) {
      // 실패 시 에러 메시지 띄우기
      setErrorMessage(getLoginErrorMessage(error));
    } finally {
      setIsLoading(false);
    }
  };

  return (
    <div className={styles.loginContainer}>
      <div className={`glass-panel ${styles.loginCard}`}>
        {/* 상단 로고 및 타이틀 */}
        <div className={styles.brandHeader}>
          <div className={styles.brandIconWrapper}>
            <Factory size={24} aria-hidden="true" />
          </div>
          <h1 className={styles.title}>FlowCraft MES 로그인</h1>
          <p className={styles.subtitle}>생산 제조 실행 시스템 통합 인증</p>
        </div>

        {/* 에러 발생 시 빨간색 경고창 표시 */}
        {errorMessage && (
          <div className={styles.errorBanner} role="alert" aria-live="polite">
            <AlertCircle size={16} aria-hidden="true" style={{ flexShrink: 0 }} />
            <span>{errorMessage}</span>
          </div>
        )}

        {/* 로그인 폼 */}
        <form onSubmit={handleLogin} className={styles.loginForm}>
          <div>
            <label htmlFor="workerId" className={styles.inputLabel}>
              작업자 사번 (ID)
            </label>
            <div className={styles.inputWrapper}>
              <User size={16} className={styles.inputIcon} aria-hidden="true" />
              <input
                id="workerId"
                name="workerId"
                type="text"
                value={workerId}
                onChange={(e) => setWorkerId(e.target.value)}
                placeholder="예: EMP-9612"
                required
                autoComplete="username"
                disabled={isLoading}
                className={styles.textInput}
              />
            </div>
          </div>

          <div>
            <label htmlFor="password" className={styles.inputLabel}>
              비밀번호 (Password)
            </label>
            <div className={styles.inputWrapper}>
              <Lock size={16} className={styles.inputIcon} aria-hidden="true" />
              <input
                id="password"
                name="password"
                type="password"
                value={password}
                onChange={(e) => setPassword(e.target.value)}
                placeholder="비밀번호 입력"
                required
                autoComplete="current-password"
                disabled={isLoading}
                className={styles.textInput}
              />
            </div>
          </div>

          {/* 로그인 버튼 (로딩 중일 때 비활성화 및 스피너 표시) */}
          <button
            type="submit"
            className={`btn btn-primary ${styles.submitBtn}`}
            disabled={isLoading}
          >
            {isLoading ? (
              <>
                <Loader2 size={16} className="spin" aria-hidden="true" />
                로그인 처리 중...
              </>
            ) : (
              <>
                <LogIn size={16} aria-hidden="true" />
                로그인
              </>
            )}
          </button>
        </form>
      </div>
    </div>
  );
}