import React, { useState } from 'react';
import { NavLink, useNavigate, useLocation } from 'react-router-dom';
import { ChevronDown, ChevronRight, LogOut } from 'lucide-react';
import userStore from '../../store/userStore';
import { RoleLabels } from '../../models/Role';
import './Sidebar.css';
import authService from '../../service/auth.service';

export default function Sidebar() {
  const navigate = useNavigate();
  const location = useLocation();
  const currentUser = userStore((state) => state.user);
  const clearCurrentUser = userStore((state) => state.clearCurrentUser);

  // 기준정보 소메뉴 열림/닫힘 상태
  const isMasterPath = location.pathname.startsWith('/master');
  const [isMasterOpen, setIsMasterOpen] = useState(true);

  const handleLogout = async () => {
    // 1. 서버에 HttpOnly 쿠키 만료 요청 및 Zustand 상태 클리어
    await authService.logout();
    // 2. 로그인 화면으로 이동
    navigate('/login');
  };

  // 기준정보 하위 10개 소메뉴 목록
  const masterSubMenus = [
    { to: '/master/products', label: '제품정보' },
    { to: '/master/materials', label: '자재정보' },
    { to: '/master/equipments', label: '설비정보' },
    { to: '/master/users', label: '사용자정보' },
    { to: '/master/partners', label: '거래처정보' },
    { to: '/master/tools', label: '치공구정보' },
    { to: '/master/roles', label: '권한관리' },
    { to: '/master/tact-times', label: '표준공수관리' },
    { to: '/master/notices', label: '공지사항' },
  ];

  // MES 핵심 업무 10개 대메뉴 목록
  const coreMenus = [
    { to: '/material', label: '자재관리' },
    { to: '/orders', label: '영업관리' },
    { to: '/document', label: '문서관리' },
    { to: '/production', label: '생산관리' },
    { to: '/shipping', label: '출하관리' },
    { to: '/inventory', label: '재고관리' },
    { to: '/equipment', label: '설비관리' },
    { to: '/quality', label: '품질관리' },
    { to: '/system', label: '시스템관리' },
    { to: '/scm', label: 'SCM관리' },
  ];

  return (
    <aside className="sidebar-container">
      <div className="sidebar-content">
        {/* 1. 상단 관제 메뉴 */}
        <div>
          <div className="sidebar-section-title">생산 관제</div>
          <nav className="sidebar-nav">
            <NavLink
              to="/"
              className={({ isActive }) => `sidebar-link ${isActive ? 'active' : ''}`}
            >
              현황판 (종합 모니터링)
            </NavLink>
            <NavLink
              to="/pop"
              target="_blank"
              className="sidebar-link highlight"
            >
              현장단말기 (POP 태블릿) ↗
            </NavLink>
          </nav>
        </div>

        {/* 2. MES 핵심 업무 메뉴 */}
        <div>
          <div className="sidebar-section-title bordered">MES 핵심 업무</div>

          <nav className="sidebar-nav">
            {/* [1] 기준정보 (소메뉴 아코디언) */}
            <div>
              <button
                onClick={() => setIsMasterOpen(!isMasterOpen)}
                className={`sidebar-accordion-btn ${isMasterPath ? 'open' : ''}`}
              >
                <span>기준정보</span>
                {isMasterOpen ? <ChevronDown size={15} /> : <ChevronRight size={15} />}
              </button>

              {/* 기준정보 하위 소메뉴 10개 */}
              {isMasterOpen && (
                <div className="sidebar-submenu-tree">
                  {masterSubMenus.map((sub) => (
                    <NavLink
                      key={sub.to}
                      to={sub.to}
                      className={({ isActive }) => `sidebar-sublink ${isActive ? 'active' : ''}`}
                    >
                      {sub.label}
                    </NavLink>
                  ))}
                </div>
              )}
            </div>

            {/* [2 ~ 11] 나머지 10개 대메뉴 */}
            {coreMenus.map((menu) => (
              <NavLink
                key={menu.to}
                to={menu.to}
                className={({ isActive }) => `sidebar-link ${isActive ? 'active' : ''}`}
              >
                {menu.label}
              </NavLink>
            ))}
          </nav>
        </div>
      </div>

      {/* 3. 하단 사용자 정보 & 로그아웃 */}
      <div className="sidebar-user-footer">
        <div className="sidebar-user-info">
          <div>
            <div className="sidebar-user-name">
              {currentUser?.workerName || '박승희 연구원'}
            </div>
            <div className="sidebar-user-role">
              {currentUser?.role ? RoleLabels[currentUser.role] : '시스템 관리자'}
            </div>
          </div>
        </div>

        <button
          onClick={handleLogout}
          title="로그아웃"
          className="sidebar-logout-btn"
        >
          <LogOut size={16} />
        </button>
      </div>
    </aside>
  );
}