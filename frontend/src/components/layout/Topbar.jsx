import React from 'react';
import { useAuth, ROLES } from '../../context/AuthContext';

export default function Topbar({
  activeWorkspace,
  onOpenSystemModal,
  onToggleMobileSidebar,
  healthData,
  healthStatus,
}) {
  const { activeRole } = useAuth();
  const currentRoleInfo = (activeRole && ROLES[activeRole]) ? ROLES[activeRole] : {
    key: 'AUTHENTICATED_USER',
    label: 'Authenticated User',
    badge: 'badge-neutral',
  };

  const workspaceLabels = {
    education: { name: 'Education Workspace', section: 'Academic Timetable & Constraints' },
    transportation: { name: 'Transportation Workspace', section: 'Transit Fleet & Route Allocation' },
    personal: { name: 'Personal Workspace', section: 'Private Schedules & Conflict Resolution' },
  };

  const ws = workspaceLabels[activeWorkspace] || workspaceLabels.education;
  const isUp = healthData?.status === 'UP';
  const isMongoConnected = healthData?.mongoStatus === 'CONNECTED';

  return (
    <header
      style={{
        minHeight: '60px',
        backgroundColor: 'var(--color-surface)',
        borderBottom: '1px solid var(--color-border)',
        display: 'flex',
        alignItems: 'center',
        justifyContent: 'space-between',
        padding: '0.6rem 1.5rem',
        position: 'sticky',
        top: 0,
        zIndex: 10,
        gap: '1rem',
        flexWrap: 'wrap',
      }}
    >
      {/* Left: Mobile Toggle & Breadcrumb Path */}
      <div style={{ display: 'flex', alignItems: 'center', gap: '0.75rem', minWidth: 0, flex: 1 }}>
        {/* Mobile Hamburger Button */}
        <button
          onClick={onToggleMobileSidebar}
          className="mobile-menu-toggle"
          style={{
            display: 'none',
            background: 'none',
            border: '1px solid var(--color-border)',
            borderRadius: '4px',
            padding: '0.35rem 0.5rem',
            cursor: 'pointer',
            color: 'var(--color-text-primary)',
            fontSize: '1rem',
            lineHeight: 1,
            flexShrink: 0,
          }}
          title="Open Menu"
        >
          ☰
        </button>

        <div
          style={{
            display: 'flex',
            alignItems: 'center',
            gap: '0.5rem',
            fontSize: '0.85rem',
            overflow: 'hidden',
            whiteSpace: 'nowrap',
            textOverflow: 'ellipsis',
          }}
        >
          <span style={{ fontFamily: 'var(--font-serif)', fontWeight: '600', color: 'var(--color-burgundy)', flexShrink: 0 }}>
            NIYOJANA
          </span>
          <span style={{ color: 'var(--color-text-faint)', flexShrink: 0 }}>/</span>
          <span style={{ fontWeight: '500', color: 'var(--color-text-secondary)', flexShrink: 0 }}>{ws.name}</span>
          <span style={{ color: 'var(--color-text-faint)', flexShrink: 0 }}>/</span>
          <span
            style={{
              color: 'var(--color-text-muted)',
              fontSize: '0.78rem',
              overflow: 'hidden',
              textOverflow: 'ellipsis',
              whiteSpace: 'nowrap',
            }}
          >
            {ws.section}
          </span>
        </div>
      </div>

      {/* Right-Side Badges & Status */}
      <div style={{ display: 'flex', alignItems: 'center', gap: '0.65rem', flexShrink: 0 }}>
        {/* Academic Calendar Context Pill */}
        <div
          className="topbar-context-pill"
          style={{
            padding: '0.3rem 0.65rem',
            background: 'var(--color-canvas-subtle)',
            border: '1px solid var(--color-border)',
            borderRadius: '4px',
            fontSize: '0.72rem',
            color: 'var(--color-text-secondary)',
            fontWeight: '500',
            whiteSpace: 'nowrap',
          }}
        >
          AY 2026–2027 &bull; Sem V
        </div>

        {/* Live Backend Connection Pill */}
        <button
          onClick={onOpenSystemModal}
          style={{
            display: 'flex',
            alignItems: 'center',
            gap: '0.45rem',
            padding: '0.32rem 0.65rem',
            borderRadius: '4px',
            fontSize: '0.72rem',
            fontWeight: '600',
            background: isUp ? 'var(--color-success-bg)' : 'var(--color-danger-bg)',
            color: isUp ? 'var(--color-success)' : 'var(--color-danger)',
            border: `1px solid ${isUp ? 'var(--color-success-border)' : 'var(--color-danger-border)'}`,
            cursor: 'pointer',
            whiteSpace: 'nowrap',
          }}
          title="Click to view full Four-Engine runtime status audit"
        >
          <span
            style={{
              width: '7px',
              height: '7px',
              borderRadius: '50%',
              backgroundColor: isUp ? 'var(--color-success)' : 'var(--color-danger)',
              flexShrink: 0,
            }}
          />
          <span>
            {healthStatus === 'loading' && 'Checking...'}
            {healthStatus === 'error' && 'Backend Offline'}
            {healthStatus === 'success' && (isMongoConnected ? 'Atlas Live' : 'Atlas Offline')}
          </span>
        </button>

        {/* Authenticated Role Badge */}
        <span className={`badge ${currentRoleInfo.badge}`} style={{ whiteSpace: 'nowrap' }}>
          {currentRoleInfo.label}
        </span>
      </div>
    </header>
  );
}