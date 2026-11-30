import React from 'react';
import { useAuth } from '../../context/AuthContext';

export default function Topbar({ activeWorkspace, onOpenSystemModal, healthData, healthStatus }) {
  const { activeRole, rolesMetadata } = useAuth();
  const currentRoleInfo = rolesMetadata[activeRole] || rolesMetadata.DEPARTMENT_COORDINATOR;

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
        height: '64px',
        backgroundColor: 'var(--color-surface)',
        borderBottom: '1px solid var(--color-border)',
        display: 'flex',
        alignItems: 'center',
        justifyContent: 'space-between',
        padding: '0 2rem',
        position: 'sticky',
        top: 0,
        zIndex: 10,
      }}
    >
      {/* Breadcrumb Path */}
      <div style={{ display: 'flex', alignItems: 'center', gap: '0.6rem', fontSize: '0.85rem' }}>
        <span style={{ fontFamily: 'var(--font-serif)', fontWeight: '600', color: 'var(--color-burgundy)' }}>
          NIYOJANA
        </span>
        <span style={{ color: 'var(--color-text-faint)' }}>/</span>
        <span style={{ fontWeight: '500', color: 'var(--color-text-secondary)' }}>{ws.name}</span>
        <span style={{ color: 'var(--color-text-faint)' }}>/</span>
        <span style={{ color: 'var(--color-text-muted)', fontSize: '0.8rem' }}>{ws.section}</span>
      </div>

      {/* Right-Side Badges & Status */}
      <div style={{ display: 'flex', alignItems: 'center', gap: '1rem' }}>
        {/* Academic Calendar Context Pill */}
        <div
          style={{
            padding: '0.3rem 0.75rem',
            background: 'var(--color-canvas-subtle)',
            border: '1px solid var(--color-border)',
            borderRadius: '4px',
            fontSize: '0.75rem',
            color: 'var(--color-text-secondary)',
            fontWeight: '500',
          }}
        >
          AY 2026–2027 • Sem V
        </div>

        {/* Live Backend Connection Pill */}
        <button
          onClick={onOpenSystemModal}
          style={{
            display: 'flex',
            alignItems: 'center',
            gap: '0.45rem',
            padding: '0.35rem 0.75rem',
            borderRadius: '4px',
            fontSize: '0.75rem',
            fontWeight: '600',
            background: isUp ? 'var(--color-success-bg)' : 'var(--color-danger-bg)',
            color: isUp ? 'var(--color-success)' : 'var(--color-danger)',
            border: `1px solid ${isUp ? 'var(--color-success-border)' : 'var(--color-danger-border)'}`,
            cursor: 'pointer',
          }}
          title="Click to view full Four-Engine runtime status"
        >
          <span
            style={{
              width: '7px',
              height: '7px',
              borderRadius: '50%',
              backgroundColor: isUp ? 'var(--color-success)' : 'var(--color-danger)',
            }}
          />
          <span>
            {healthStatus === 'loading' && 'Checking...'}
            {healthStatus === 'error' && 'Backend Offline'}
            {healthStatus === 'success' && (isMongoConnected ? 'Atlas Live: niyojana' : 'Atlas Offline')}
          </span>
        </button>

        {/* Current Active Role Badge */}
        <span className={`badge ${currentRoleInfo.badge}`}>{currentRoleInfo.label}</span>
      </div>
    </header>
  );
}