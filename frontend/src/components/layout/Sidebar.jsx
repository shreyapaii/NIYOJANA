import React from 'react';
import { useAuth, ROLES } from '../../context/AuthContext';

export default function Sidebar({
  activeWorkspace,
  onSelectWorkspace,
  onOpenSystemModal,
  isMongoConnected,
  isOpen,
  onClose,
  isExperimentActive = true,
}) {
  const { user, activeRole, logout } = useAuth();

  // Fallback to STUDENT role metadata if role is unspecified
  const currentRoleInfo = (activeRole && ROLES[activeRole]) ? ROLES[activeRole] : {
    key: 'AUTHENTICATED_USER',
    label: 'Authenticated User',
    badge: 'badge-neutral',
    description: 'System user identity',
  };

  const workspaces = [
    ...(isExperimentActive ? [{
      id: 'welcome',
      number: '00',
      title: 'Welcome Screen',
      subtitle: 'BASE CLUB Hero Overview',
      roles: ['SUPER_ADMIN', 'INSTITUTION_ADMIN', 'TEACHER', 'STUDENT', 'TRANSPORT_COORDINATOR', 'DRIVER'],
    }] : []),
    {
      id: 'education',
      number: '01',
      title: 'Education Workspace',
      subtitle: 'Classes, Faculty & Constraints',
      roles: ['SUPER_ADMIN', 'INSTITUTION_ADMIN', 'TEACHER', 'STUDENT'],
    },
    {
      id: 'transportation',
      number: '02',
      title: 'Transportation Workspace',
      subtitle: 'Fleet Routes, Vehicles & Drivers',
      roles: ['SUPER_ADMIN', 'INSTITUTION_ADMIN', 'TRANSPORT_COORDINATOR', 'DRIVER', 'STUDENT'],
    },
    {
      id: 'personal',
      number: '03',
      title: 'Personal Workspace',
      subtitle: 'Private Calendar & Conflict Sync',
      roles: ['SUPER_ADMIN', 'INSTITUTION_ADMIN', 'TEACHER', 'STUDENT', 'TRANSPORT_COORDINATOR', 'DRIVER'],
    },
  ];

  return (
    <>
      {/* Mobile Backdrop Overlay */}
      {isOpen && (
        <div
          onClick={onClose}
          style={{
            position: 'fixed',
            inset: 0,
            backgroundColor: 'rgba(28, 25, 23, 0.5)',
            backdropFilter: 'blur(3px)',
            zIndex: 40,
          }}
          className="sidebar-backdrop"
        />
      )}

      <aside
        className={`editorial-sidebar ${isOpen ? 'sidebar-open' : ''}`}
        style={{
          width: '280px',
          minWidth: '280px',
          maxWidth: '280px',
          backgroundColor: 'var(--color-surface)',
          borderRight: '1px solid var(--color-border)',
          display: 'flex',
          flexDirection: 'column',
          justifyContent: 'space-between',
          height: '100vh',
          position: 'sticky',
          top: 0,
          zIndex: 50,
          transition: 'transform 0.25s cubic-bezier(0.16, 1, 0.3, 1)',
        }}
      >
        {/* Top Section: Brand & Role Metadata */}
        <div>
          {/* Brand Header */}
          <div
            style={{
              padding: '1.25rem 1.5rem',
              borderBottom: '1px solid var(--color-border-subtle)',
              display: 'flex',
              alignItems: 'center',
              justifyContent: 'space-between',
            }}
          >
            <div style={{ display: 'flex', alignItems: 'center', gap: '0.75rem' }}>
              <div
                style={{
                  width: '36px',
                  height: '36px',
                  borderRadius: '6px',
                  background: 'linear-gradient(135deg, var(--color-burgundy-light) 0%, var(--color-burgundy) 100%)',
                  border: '1px solid var(--color-brass-light)',
                  display: 'flex',
                  alignItems: 'center',
                  justifyContent: 'center',
                  boxShadow: 'var(--shadow-subtle)',
                  flexShrink: 0,
                }}
              >
                <span
                  style={{
                    fontFamily: 'var(--font-serif)',
                    fontSize: '1.2rem',
                    fontWeight: '600',
                    color: '#FAF7F2',
                  }}
                >
                  N
                </span>
              </div>
              <div style={{ minWidth: 0 }}>
                <h1
                  style={{
                    fontFamily: 'var(--font-serif)',
                    fontSize: '1.25rem',
                    fontWeight: '600',
                    color: 'var(--color-text-primary)',
                    letterSpacing: '-0.02em',
                    lineHeight: 1.2,
                  }}
                >
                  NIYOJANA
                </h1>
                <p
                  style={{
                    fontSize: '0.65rem',
                    color: 'var(--color-text-muted)',
                    textTransform: 'uppercase',
                    letterSpacing: '0.06em',
                    fontWeight: '600',
                    whiteSpace: 'nowrap',
                    overflow: 'hidden',
                    textOverflow: 'ellipsis',
                  }}
                >
                  Scheduling Platform
                </p>
              </div>
            </div>

            {/* Mobile close button */}
            <button
              onClick={onClose}
              className="sidebar-close-btn"
              style={{
                display: 'none',
                background: 'none',
                border: 'none',
                fontSize: '1.4rem',
                color: 'var(--color-text-muted)',
                cursor: 'pointer',
                padding: '0.2rem',
              }}
              title="Close Navigation"
            >
              &times;
            </button>
          </div>

          {/* Active Verified Role (Strictly derived from authenticated session, no bypass) */}
          <div
            style={{
              padding: '0.85rem 1.25rem',
              background: 'var(--color-canvas-subtle)',
              borderBottom: '1px solid var(--color-border)',
            }}
          >
            <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '0.35rem' }}>
              <span className="editorial-kicker" style={{ fontSize: '0.68rem' }}>Session Role</span>
              <span className={`badge ${currentRoleInfo.badge}`}>{currentRoleInfo.key}</span>
            </div>
            <div
              style={{
                fontSize: '0.85rem',
                fontWeight: '600',
                color: 'var(--color-text-primary)',
                fontFamily: 'var(--font-serif)',
              }}
            >
              {currentRoleInfo.label}
            </div>
            <p style={{ fontSize: '0.7rem', color: 'var(--color-text-muted)', marginTop: '0.2rem', lineHeight: 1.35 }}>
              {currentRoleInfo.description}
            </p>
          </div>

          {/* Workspace Navigation Links */}
          <div style={{ padding: '1.25rem 1rem' }}>
            <div
              style={{
                fontSize: '0.68rem',
                fontWeight: '600',
                textTransform: 'uppercase',
                letterSpacing: '0.1em',
                color: 'var(--color-text-muted)',
                marginBottom: '0.75rem',
                paddingLeft: '0.5rem',
              }}
            >
              Core Workspaces
            </div>

            <nav style={{ display: 'flex', flexDirection: 'column', gap: '0.35rem' }}>
              {workspaces.map((ws) => {
                const isActive = activeWorkspace === ws.id;
                const hasAccess = !activeRole || ws.roles.includes(activeRole);

                return (
                  <button
                    key={ws.id}
                    onClick={() => {
                      onSelectWorkspace(ws.id);
                      if (onClose) onClose();
                    }}
                    style={{
                      display: 'flex',
                      alignItems: 'flex-start',
                      gap: '0.75rem',
                      padding: '0.75rem 0.85rem',
                      borderRadius: '6px',
                      textAlign: 'left',
                      background: isActive ? 'var(--color-burgundy-subtle)' : 'transparent',
                      border: `1px solid ${isActive ? 'var(--color-burgundy-border)' : 'transparent'}`,
                      opacity: hasAccess ? 1 : 0.65,
                      cursor: 'pointer',
                      width: '100%',
                    }}
                  >
                    <span
                      style={{
                        fontFamily: 'var(--font-mono)',
                        fontSize: '0.72rem',
                        fontWeight: '600',
                        color: isActive ? 'var(--color-burgundy)' : 'var(--color-brass)',
                        marginTop: '0.1rem',
                        flexShrink: 0,
                      }}
                    >
                      {ws.number}
                    </span>
                    <div style={{ flex: 1, minWidth: 0 }}>
                      <div
                        style={{
                          fontFamily: 'var(--font-sans)',
                          fontSize: '0.85rem',
                          fontWeight: isActive ? '600' : '500',
                          color: isActive ? 'var(--color-burgundy)' : 'var(--color-text-primary)',
                          whiteSpace: 'nowrap',
                          overflow: 'hidden',
                          textOverflow: 'ellipsis',
                        }}
                      >
                        {ws.title}
                      </div>
                      <div
                        style={{
                          fontSize: '0.72rem',
                          color: isActive ? 'var(--color-burgundy-light)' : 'var(--color-text-muted)',
                          marginTop: '0.15rem',
                          whiteSpace: 'nowrap',
                          overflow: 'hidden',
                          textOverflow: 'ellipsis',
                        }}
                      >
                        {ws.subtitle}
                      </div>
                    </div>
                  </button>
                );
              })}
            </nav>
          </div>
        </div>

        {/* Bottom Section: Architecture Diagnostics & User Profile */}
        <div style={{ borderTop: '1px solid var(--color-border)', background: 'var(--color-canvas)' }}>
          {/* Architecture Diagnostics Action */}
          <div style={{ padding: '0.75rem 1.25rem', borderBottom: '1px solid var(--color-border-subtle)' }}>
            <button
              onClick={() => {
                onOpenSystemModal();
                if (onClose) onClose();
              }}
              className="btn-editorial-secondary"
              style={{
                width: '100%',
                fontSize: '0.75rem',
                justifyContent: 'space-between',
                padding: '0.45rem 0.75rem',
              }}
            >
              <span style={{ display: 'flex', alignItems: 'center', gap: '0.45rem' }}>
                <span
                  style={{
                    width: '8px',
                    height: '8px',
                    borderRadius: '50%',
                    backgroundColor: isMongoConnected ? 'var(--color-success)' : 'var(--color-danger)',
                    flexShrink: 0,
                  }}
                />
                Four Engines Audit
              </span>
              <span style={{ fontSize: '0.7rem', color: 'var(--color-text-muted)' }}>Inspect &rarr;</span>
            </button>
          </div>

          {/* User Identity & Logout */}
          <div style={{ padding: '0.85rem 1.25rem', display: 'flex', alignItems: 'center', justifyContent: 'space-between', gap: '0.5rem' }}>
            <div style={{ overflow: 'hidden', minWidth: 0 }}>
              <div
                style={{
                  fontSize: '0.825rem',
                  fontWeight: '600',
                  color: 'var(--color-text-primary)',
                  overflow: 'hidden',
                  textOverflow: 'ellipsis',
                  whiteSpace: 'nowrap',
                }}
              >
                {user?.fullName || user?.username || 'Authenticated User'}
              </div>
              <div
                style={{
                  fontSize: '0.7rem',
                  color: 'var(--color-text-muted)',
                  overflow: 'hidden',
                  textOverflow: 'ellipsis',
                  whiteSpace: 'nowrap',
                }}
              >
                {user?.institutionId || 'GLOBAL'} &bull; {user?.email || 'user@niyojana.edu'}
              </div>
            </div>

            <button
              onClick={logout}
              title="Sign out of NIYOJANA"
              style={{
                padding: '0.35rem 0.65rem',
                borderRadius: '4px',
                border: '1px solid var(--color-border)',
                background: 'var(--color-surface)',
                color: 'var(--color-burgundy)',
                fontSize: '0.72rem',
                fontWeight: '600',
                cursor: 'pointer',
                flexShrink: 0,
              }}
            >
              Exit
            </button>
          </div>
        </div>
      </aside>
    </>
  );
}