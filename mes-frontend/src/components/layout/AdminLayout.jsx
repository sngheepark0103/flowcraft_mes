import React from 'react';
import Navbar from './Navbar';
import Sidebar from './Sidebar';

export default function AdminLayout({ children }) {
  return (
    <div style={{ display: 'flex', flexDirection: 'column', minHeight: '100vh', background: 'var(--bg-primary)' }}>
      <Navbar />
      <div style={{ display: 'flex', flex: 1 }}>
        <Sidebar />
        <main style={{
          flex: 1,
          padding: '24px 32px',
          overflowY: 'auto',
          height: 'calc(100vh - 64px)',
          background: 'radial-gradient(ellipse at top right, rgba(59, 130, 246, 0.05), transparent 50%)'
        }}>
          {children}
        </main>
      </div>
    </div>
  );
}
