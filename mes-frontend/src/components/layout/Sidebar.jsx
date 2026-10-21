import React from 'react';
import { NavLink } from 'react-router-dom';
import { LayoutDashboard, FileSpreadsheet, Cog, PackageCheck, BarChart3, Database } from 'lucide-react';

export default function Sidebar() {
  const menuItems = [
    { to: '/', label: '통합 모니터링', icon: LayoutDashboard },
    { to: '/orders', label: '수주 및 생산지시', icon: FileSpreadsheet },
    { to: '/master', label: '기준정보 관리 (BOM)', icon: Database },
    { to: '/inventory', label: '재고 및 출하관리', icon: PackageCheck },
    { to: '/analytics', label: '설비 부하율 분석', icon: BarChart3 },
  ];

  return (
    <aside style={{
      width: '240px',
      borderRight: '1px solid var(--border-color)',
      background: 'rgba(11, 15, 25, 0.95)',
      display: 'flex',
      flexDirection: 'column',
      justifyContent: 'space-between',
      padding: '20px 12px',
      height: 'calc(100vh - 64px)'
    }}>
      <div>
        <div style={{ padding: '0 12px 12px', fontSize: '0.7rem', fontWeight: 700, color: 'var(--text-dim)', textTransform: 'uppercase', letterSpacing: '0.08em' }}>
          Manufacturing Core
        </div>
        <nav style={{ display: 'flex', flexDirection: 'column', gap: '4px' }}>
          {menuItems.map((item) => {
            const Icon = item.icon;
            return (
              <NavLink
                key={item.to}
                to={item.to}
                style={({ isActive }) => ({
                  display: 'flex',
                  alignItems: 'center',
                  gap: '12px',
                  padding: '10px 14px',
                  borderRadius: 'var(--radius-md)',
                  color: isActive ? '#fff' : 'var(--text-muted)',
                  background: isActive ? 'linear-gradient(135deg, rgba(59, 130, 246, 0.2) 0%, rgba(37, 99, 235, 0.1) 100%)' : 'transparent',
                  border: isActive ? '1px solid rgba(59, 130, 246, 0.35)' : '1px solid transparent',
                  fontWeight: isActive ? 600 : 500,
                  fontSize: '0.875rem',
                  textDecoration: 'none',
                  transition: 'all 0.15s'
                })}
              >
                <Icon size={18} />
                <span>{item.label}</span>
              </NavLink>
            );
          })}
        </nav>
      </div>

      {/* User Info card */}
      <div style={{
        background: 'rgba(255, 255, 255, 0.03)',
        border: '1px solid var(--border-color)',
        borderRadius: 'var(--radius-md)',
        padding: '12px',
        display: 'flex',
        alignItems: 'center',
        gap: '10px'
      }}>
        <div style={{
          width: '32px',
          height: '32px',
          borderRadius: '50%',
          background: 'linear-gradient(135deg, #10b981 0%, #059669 100%)',
          display: 'flex',
          alignItems: 'center',
          justifyContent: 'center',
          fontWeight: 700,
          fontSize: '0.8rem',
          color: '#fff'
        }}>
          박
        </div>
        <div>
          <div style={{ fontSize: '0.8rem', fontWeight: 600, color: '#fff' }}>박승희 연구원</div>
          <div style={{ fontSize: '0.7rem', color: 'var(--text-dim)' }}>생산기술 / 시스템관리</div>
        </div>
      </div>
    </aside>
  );
}
