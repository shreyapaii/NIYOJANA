import React, { useState } from 'react';
import { useAuth } from '../../context/AuthContext';

export default function Sidebar({
  activeWorkspace,
  onSelectWorkspace,
  onOpenSystemModal,
  isMongoConnected,
}) {
  const { user, activeRole, switchRole, logout, rolesMetadata } = useAuth();
  const [roleDropdownOpen, setRoleDropdownOpen] = useState(false);

  const currentRoleInfo = rolesMetadata[activeRole] || rolesMetadata.DEPARTMENT_COORDINATOR;

  const workspaces = [
    {
      id: 'education',
      number: '01',
      title: 'Education Workspace',
      subtitle: 'Classes, Faculty & Constraints',
      roles: ['SUPER_ADMIN', 'INSTITUTION_ADMIN', 'DEPARTMENT_COORDINATOR', 'TEACHER', 'STUDENT'],
    },
    {
      id: 'transportation',
      number: '02',
      title: 'Transportation Workspace',
      subtitle: 'Fleet Routes, Vehicles & Drivers',
      roles: ['SUPER_ADMIN', 'INSTITUTION_ADMIN', 'TRANSPORT_STAFF', 'STUDENT'],
    },
    {
      id: 'personal',
      number: '03',
      title: 'Personal Workspace',
      subtitle: 'Private Calendar & Conflict Sync',
      roles: ['SUPER_ADMIN', 'INSTITUTION_ADMIN', 'DEPARTMENT_COORDINATOR', 'TEACHER', 'STUDENT', 'TRANSPORT_STAFF'],
    },
  ];

  return (
    <aside
      style={{
        width: '280px',
        minWidth: '280px',
        backgroundColor: 'var(--color-surface)',
        borderRight: '1px solid var(--color-border)',
        display: 'flex',
        flexDirection: 'column',
        justifyContent: 'space-between',
        height: '100vh',
        position: 'sticky',
        top: 0,
        zIndex: 20,
      }}
    >
      {/* Top Section: Brand & Role Switcher */}
      <div>
        {/* Brand Header */}
        <div
          style={{
            padding: '1.5rem 1.5rem 1.25rem 1.5rem',
            borderBottom: '1px solid var(--color-border-subtle)',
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
            <div>
              <h1
                style={{
                  fontFamily: 'var(--font-serif)',
                  fontSize: '1.3rem',
                  fontWeight: '600',
                  color: 'var(--color-text-primary)',
                  letterSpacing: '-0.02em',
                }}
              >
                NIYOJANA
              </h1>
              <p
                style={{
                  fontSize: '0.68rem',
                  color: 'var(--color-text-muted)',
                  textTransform: 'uppercase',
                  letterSpacing: '0.06em',
                  fontWeight: '600',
                }}
              >
                Scheduling Integration
              </p>
            </div>
          </div>
        </div>

        {/* Active Role Selector / Inspector */}
        <div
          style={{
            padding: '1rem 1.5rem',
            background: 'var(--color-canvas-subtle)',
            borderBottom: '1px solid var(--color-border)',
          }}
        >
          <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '0.35rem' }}>
            <span className="editorial-kicker">Active Identity</span>
            <span className={`badge ${currentRoleInfo.badge}`}>{currentRoleInfo.key}</span>
          </div>

          <button
            type="button"
            onClick={() => setRoleDropdownOpen(!roleDropdownOpen)}
            style={{
              width: '100%',
              textAlign: 'left',
              background: 'var(--color-surface)',
              border: '1px solid var(--color-border)',
              borderRadius: '5px',
              padding: '0.45rem 0.65rem',
              fontSize: '0.8rem',
              fontWeight: '500',
              color: 'var(--color-text-primary)',
              display: 'flex',
              justifyContent: 'space-between',
              alignItems: 'center',
              marginTop: '0.25rem',
            }}
          >
            <span style={{ overflow: 'hidden', textOverflow: 'ellipsis', whiteSpace: 'nowrap' }}>
              {currentRoleInfo.label}
            </span>
            <span style={{ fontSize: '0.7rem', color: 'var(--color-text-muted)' }}>
              {roleDropdownOpen ? '▲' : '▼'}
            </span>
          </button>

          {roleDropdownOpen && (
            <div
              style={{
                marginTop: '0.5rem',
                background: 'var(--color-surface)',
                border: '1px solid var(--color-border)',
                borderRadius: '5px',
                boxShadow: 'var(--shadow-editorial)',
                maxHeight: '220px',
                overflowY: 'auto',
              }}
            >
              {Object.values(rolesMetadata).map((r) => (
                <button
                  key={r.key}
                  type="button"
                  onClick={() => {
                    switchRole(r.key);
                    setRoleDropdownOpen(false);
                  }}
                  style={{
                    width: '100%',
                    textAlign: 'left',
                    padding: '0.5rem 0.75rem',
                    fontSize: '0.78rem',
                    borderBottom: '1px solid var(--color-border-subtle)',
                    background: r.key === activeRole ? 'var(--color-burgundy-subtle)' : 'transparent',
                    color: r.key === activeRole ? 'var(--color-burgundy)' : 'var(--color-text-primary)',
                    fontWeight: r.key === activeRole ? '600' : '400',
                  }}
                >
                  <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
                    <span>{r.label}</span>
                    <span style={{ fontSize: '0.65rem', color: 'var(--color-text-muted)' }}>{r.key}</span>
                  </div>
                </button>
              ))}
            </div>
          )}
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
              const hasAccess = ws.roles.includes(activeRole);

              return (
                <button
                  key={ws.id}
                  onClick={() => onSelectWorkspace(ws.id)}
                  style={{
                    display: 'flex',
                    alignItems: 'flex-start',
                    gap: '0.75rem',
                    padding: '0.75rem 0.85rem',
                    borderRadius: '6px',
                    textAlign: 'left',
                    background: isActive ? 'var(--color-burgundy-subtle)' : 'transparent',
                    border: `1px solid ${isActive ? 'var(--color-burgundy-border)' : 'transparent'}`,
                    opacity: hasAccess ? 1 : 0.6,
                    cursor: 'pointer',
                  }}
                >
                  <span
                    style={{
                      fontFamily: 'var(--font-mono)',
                      fontSize: '0.72rem',
                      fontWeight: '600',
                      color: isActive ? 'var(--color-burgundy)' : 'var(--color-brass)',
                      marginTop: '0.1rem',
                    }}
                  >
                    {ws.number}
                  </span>
                  <div style={{ flex: 1 }}>
                    <div
                      style={{
                        fontFamily: 'var(--font-sans)',
                        fontSize: '0.85rem',
                        fontWeight: isActive ? '600' : '500',
                        color: isActive ? 'var(--color-burgundy)' : 'var(--color-text-primary)',
                      }}
                    >
                      {ws.title}
                    </div>
                    <div
                      style={{
                        fontSize: '0.72rem',
                        color: isActive ? 'var(--color-burgundy-light)' : 'var(--color-text-muted)',
                        marginTop: '0.15rem',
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
        <div style={{ padding: '0.85rem 1.25rem', borderBottom: '1px solid var(--color-border-subtle)' }}>
          <button
            onClick={onOpenSystemModal}
            className="btn-editorial-secondary"
            style={{
              width: '100%',
              fontSize: '0.78rem',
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
                }}
              />
              Four-Engine Status
            </span>
            <span style={{ fontSize: '0.7rem', color: 'var(--color-text-muted)' }}>Inspect &rarr;</span>
          </button>
        </div>

        {/* User Identity & Logout */}
        <div style={{ padding: '1rem 1.25rem', display: 'flex', alignItems: 'center', justifyContent: 'space-between' }}>
          <div style={{ overflow: 'hidden' }}>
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
              {user?.fullName || 'Academic Evaluator'}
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
              {user?.institutionId || 'INST-PESU-01'} • {user?.username || 'evaluator'}
            </div>
          </div>

          <button
            onClick={logout}
            title="Sign out of NIYOJANA"
            style={{
              padding: '0.4rem 0.6rem',
              borderRadius: '4px',
              border: '1px solid var(--color-border)',
              background: 'var(--color-surface)',
              color: 'var(--color-burgundy)',
              fontSize: '0.72rem',
              fontWeight: '600',
              cursor: 'pointer',
            }}
          >
            Exit
          </button>
        </div>
      </div>
    </aside>
  );
}