import React, { useState, useEffect } from 'react';
import { useAuth, ROLES } from '../../context/AuthContext';
import { apiGetInstitutions } from '../../api/client';

export default function Topbar({
  activeWorkspace,
  onOpenSystemModal,
  onToggleMobileSidebar,
  healthData,
  healthStatus,
  onReplayPreloader,
  isExperimentActive = true,
  onToggleExperiment,
}) {
  const { activeRole, accessToken, targetInstitutionId, setTargetInstitutionId } = useAuth();
  const [institutions, setInstitutions] = useState([]);

  const currentRoleInfo = (activeRole && ROLES[activeRole]) ? ROLES[activeRole] : {
    key: 'AUTHENTICATED_USER',
    label: 'Authenticated User',
    badge: 'badge-neutral',
  };

  const workspaceLabels = {
    welcome: { name: 'Welcome Screen', section: 'Interactive Platform Overview' },
    education: { name: 'Education Workspace', section: 'Academic Timetable & Constraints' },
    transportation: { name: 'Transportation Workspace', section: 'Transit Fleet & Route Allocation' },
    personal: { name: 'Personal Workspace', section: 'Private Schedules & Conflict Resolution' },
  };

  const ws = workspaceLabels[activeWorkspace] || (isExperimentActive && activeWorkspace === 'welcome' ? workspaceLabels.welcome : workspaceLabels.education);
  const isUp = healthData?.status === 'UP';

  // Load institutions for Super Admin tenant switcher
  useEffect(() => {
    if (activeRole === 'SUPER_ADMIN' && accessToken) {
      apiGetInstitutions(accessToken)
        .then((data) => {
          if (Array.isArray(data)) setInstitutions(data);
        })
        .catch(() => {});
    }
  }, [activeRole, accessToken]);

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
      <div style={{ display: 'flex', alignItems: 'center', gap: '0.65rem', flexShrink: 0, flexWrap: 'wrap' }}>
        {/* Super Admin Tenant Targeting Control */}
        {activeRole === 'SUPER_ADMIN' && (
          <div style={{ display: 'flex', alignItems: 'center', gap: '0.4rem', fontSize: '0.75rem' }}>
            <span style={{ fontWeight: 600, color: 'var(--color-burgundy)' }}>Target:</span>
            <select
              value={targetInstitutionId || ''}
              onChange={(e) => setTargetInstitutionId(e.target.value || null)}
              style={{
                padding: '0.25rem 0.5rem',
                borderRadius: '4px',
                border: '1px solid var(--color-burgundy-border)',
                backgroundColor: 'var(--color-burgundy-subtle)',
                color: 'var(--color-burgundy)',
                fontSize: '0.75rem',
                fontWeight: 600,
              }}
            >
              <option value="">🌐 GLOBAL Mode (Platform)</option>
              {institutions.map((inst) => (
                <option key={inst.id} value={inst.id}>
                  🏛️ {inst.name} ({inst.code})
                </option>
              ))}
            </select>
          </div>
        )}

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
          AY 2026–2027 • Sem V
        </div>

        {/* 21st.dev Cinematic Preloader Trigger */}
        {onReplayPreloader && (
          <button
            onClick={onReplayPreloader}
            style={{
              padding: '0.3rem 0.65rem',
              borderRadius: '4px',
              border: '1px solid var(--color-brass)',
              background: 'var(--color-brass-subtle)',
              color: 'var(--color-brass)',
              fontSize: '0.72rem',
              fontWeight: 600,
              cursor: 'pointer',
              display: 'flex',
              alignItems: 'center',
              gap: '0.3rem',
              whiteSpace: 'nowrap',
            }}
            title="Replay the 21st.dev Prism Comet WebGL Preloader transition"
          >
            <span>✦</span> Preloader
          </button>
        )}

        {/* 21st.dev Experience Toggle (Guarantees Reversibility) */}
        {onToggleExperiment && (
          <button
            onClick={onToggleExperiment}
            style={{
              padding: '0.3rem 0.65rem',
              borderRadius: '4px',
              border: '1px solid var(--color-border)',
              background: isExperimentActive ? 'var(--color-burgundy-subtle)' : 'var(--color-canvas-subtle)',
              color: isExperimentActive ? 'var(--color-burgundy)' : 'var(--color-text-muted)',
              fontSize: '0.72rem',
              fontWeight: 600,
              cursor: 'pointer',
              whiteSpace: 'nowrap',
            }}
            title="Toggle between the 21st.dev Hero/Preloader experience and Classic View"
          >
            {isExperimentActive ? '🎨 21st.dev UI ON' : 'Classic View'}
          </button>
        )}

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
              backgroundColor: isUp ? '#10B981' : '#EF4444',
              display: 'inline-block',
              flexShrink: 0,
            }}
          />
          {healthStatus === 'loading' ? 'Probing...' : isUp ? 'Backend UP' : 'Backend OFFLINE'}
        </button>

        {/* Active Role Identity Pill */}
        <div
          style={{
            display: 'flex',
            alignItems: 'center',
            gap: '0.35rem',
            padding: '0.3rem 0.65rem',
            borderRadius: '4px',
            border: '1px solid var(--color-border)',
            background: 'var(--color-surface)',
            fontSize: '0.72rem',
            fontWeight: '600',
            color: 'var(--color-text-primary)',
            whiteSpace: 'nowrap',
          }}
        >
          <span className={`badge ${currentRoleInfo.badge}`} style={{ fontSize: '0.65rem', padding: '0.1rem 0.4rem' }}>
            {currentRoleInfo.label}
          </span>
        </div>
      </div>
    </header>
  );
}
