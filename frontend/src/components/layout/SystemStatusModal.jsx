import React from 'react';

/**
 * Four Engines Architecture & System Status Modal
 * 
 * Provides transparent runtime inspection of:
 * - Engine 1: Academic Scheduling & Validation (DAA/DSA - CSP Solver)
 * - Engine 2: Web Interaction & Workflow (Web Tech - Spring Security 6 & REST)
 * - Engine 3: Scheduling Execution & Coordination (OS - Concurrency & Snapshots)
 * - Engine 4: Scheduling Data Management (DBMS - MongoDB Atlas Multi-Tenant)
 */
export default function SystemStatusModal({ isOpen, onClose, healthData, healthStatus, onRefresh }) {
  if (!isOpen) return null;

  const isUp = healthData?.status === 'UP';
  const isMongoConnected = healthData?.mongoStatus === 'CONNECTED';

  return (
    <div
      style={{
        position: 'fixed',
        top: 0,
        left: 0,
        right: 0,
        bottom: 0,
        backgroundColor: 'rgba(28, 25, 23, 0.65)',
        backdropFilter: 'blur(4px)',
        zIndex: 100,
        display: 'flex',
        alignItems: 'center',
        justifyContent: 'center',
        padding: '1.5rem',
      }}
      onClick={onClose}
    >
      <div
        className="editorial-card"
        style={{
          width: '100%',
          maxWidth: '720px',
          maxHeight: '90vh',
          overflowY: 'auto',
          boxShadow: 'var(--shadow-elevated)',
          padding: '2rem',
          position: 'relative',
        }}
        onClick={(e) => e.stopPropagation()}
      >
        {/* Header */}
        <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'flex-start', marginBottom: '1.5rem', paddingBottom: '1rem', borderBottom: '1px solid var(--color-border)' }}>
          <div>
            <div className="editorial-kicker" style={{ marginBottom: '0.25rem' }}>Core Architecture Diagnostics</div>
            <h2 style={{ fontSize: '1.5rem', color: 'var(--color-text-primary)' }}>System &amp; Engine Infrastructure</h2>
            <p className="editorial-caption" style={{ marginTop: '0.25rem' }}>
              Real-time runtime inspection across the four foundational academic computer science disciplines.
            </p>
          </div>
          <button
            onClick={onClose}
            className="btn-editorial-subtle"
            style={{ fontSize: '1.25rem', lineHeight: 1, padding: '0.25rem 0.5rem' }}
          >
            &times;
          </button>
        </div>

        {/* Live Backend Connection Card */}
        <div
          style={{
            background: isUp ? 'var(--color-success-bg)' : 'var(--color-danger-bg)',
            border: `1px solid ${isUp ? 'var(--color-success-border)' : 'var(--color-danger-border)'}`,
            borderRadius: '6px',
            padding: '1.25rem',
            marginBottom: '1.5rem',
          }}
        >
          <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
            <div>
              <div style={{ display: 'flex', alignItems: 'center', gap: '0.5rem' }}>
                <span
                  style={{
                    width: '10px',
                    height: '10px',
                    borderRadius: '50%',
                    backgroundColor: isUp ? 'var(--color-success)' : 'var(--color-danger)',
                    display: 'inline-block',
                  }}
                />
                <h4 style={{ color: isUp ? 'var(--color-success)' : 'var(--color-danger)', margin: 0 }}>
                  Backend Status: {healthData?.status || (healthStatus === 'loading' ? 'CHECKING...' : 'DISCONNECTED')}
                </h4>
              </div>
              <p style={{ fontSize: '0.8rem', color: 'var(--color-text-secondary)', marginTop: '0.35rem' }}>
                Spring Boot 3.3.5 / Java {healthData?.javaVersion || '21'} • Target Port: 8081 • API Base: <code>/api/v1/health</code>
              </p>
            </div>
            <button
              onClick={onRefresh}
              className="btn-editorial-secondary"
              style={{ fontSize: '0.78rem', padding: '0.35rem 0.75rem' }}
            >
              Probe Endpoint
            </button>
          </div>
        </div>

        {/* Four Engines Architecture Grid */}
        <div style={{ marginBottom: '1.75rem' }}>
          <h4 style={{ fontSize: '0.95rem', marginBottom: '1rem', color: 'var(--color-text-primary)', textTransform: 'uppercase', letterSpacing: '0.05em' }}>
            Four-Engine Subject Alignment
          </h4>

          <div style={{ display: 'grid', gridTemplateColumns: 'repeat(auto-fit, minmax(280px, 1fr))', gap: '1rem' }}>
            {/* Engine 1: DAA */}
            <div style={{ background: 'var(--color-canvas-subtle)', padding: '1rem', borderRadius: '6px', border: '1px solid var(--color-border)' }}>
              <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '0.5rem' }}>
                <strong style={{ fontSize: '0.875rem', color: 'var(--color-burgundy)' }}>Engine 1: DAA / DSA</strong>
                <span className="badge badge-neutral">CSP Solver</span>
              </div>
              <p style={{ fontSize: '0.78rem', color: 'var(--color-text-secondary)', lineHeight: 1.45, marginBottom: '0.5rem' }}>
                Academic Scheduling &amp; Validation Engine using Backtracking, Arc Consistency (AC-3), MRV heuristics, and hard/soft constraint solvers.
              </p>
              <div style={{ fontSize: '0.72rem', color: 'var(--color-text-muted)' }}>
                Status: <span style={{ color: 'var(--color-brass)', fontWeight: '600' }}>{healthData?.engines?.engine1_academic_scheduling || 'STANDBY (Phases 8-10)'}</span>
              </div>
            </div>

            {/* Engine 2: Web Tech */}
            <div style={{ background: 'var(--color-canvas-subtle)', padding: '1rem', borderRadius: '6px', border: '1px solid var(--color-border)' }}>
              <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '0.5rem' }}>
                <strong style={{ fontSize: '0.875rem', color: 'var(--color-burgundy)' }}>Engine 2: Web Technology</strong>
                <span className="badge badge-success">REST &amp; JWT</span>
              </div>
              <p style={{ fontSize: '0.78rem', color: 'var(--color-text-secondary)', lineHeight: 1.45, marginBottom: '0.5rem' }}>
                Web Interaction &amp; Workflow Engine with Spring Security 6, Stateless JWT access tokens, RFC 6265 HTTP-only cookies, and React 18 frontend.
              </p>
              <div style={{ fontSize: '0.72rem', color: 'var(--color-text-muted)' }}>
                Status: <span style={{ color: 'var(--color-success)', fontWeight: '600' }}>{healthData?.engines?.engine2_web_workflow || 'OPERATIONAL (Stage 4.1)'}</span>
              </div>
            </div>

            {/* Engine 3: OS */}
            <div style={{ background: 'var(--color-canvas-subtle)', padding: '1rem', borderRadius: '6px', border: '1px solid var(--color-border)' }}>
              <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '0.5rem' }}>
                <strong style={{ fontSize: '0.875rem', color: 'var(--color-burgundy)' }}>Engine 3: Operating Systems</strong>
                <span className="badge badge-neutral">Concurrency</span>
              </div>
              <p style={{ fontSize: '0.78rem', color: 'var(--color-text-secondary)', lineHeight: 1.45, marginBottom: '0.5rem' }}>
                Scheduling Execution &amp; Resource Coordination Engine: Custom thread pools, task decorators, distributed lock with fencing tokens, and timeout isolation.
              </p>
              <div style={{ fontSize: '0.72rem', color: 'var(--color-text-muted)' }}>
                Status: <span style={{ color: 'var(--color-brass)', fontWeight: '600' }}>{healthData?.engines?.engine3_execution_coordination || 'STANDBY (Phases 9 & 13)'}</span>
              </div>
            </div>

            {/* Engine 4: DBMS */}
            <div style={{ background: 'var(--color-canvas-subtle)', padding: '1rem', borderRadius: '6px', border: '1px solid var(--color-border)' }}>
              <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '0.5rem' }}>
                <strong style={{ fontSize: '0.875rem', color: 'var(--color-burgundy)' }}>Engine 4: DBMS (MongoDB)</strong>
                <span className={`badge ${isMongoConnected ? 'badge-success' : 'badge-danger'}`}>
                  {isMongoConnected ? 'Atlas Replica Set' : 'Offline'}
                </span>
              </div>
              <p style={{ fontSize: '0.78rem', color: 'var(--color-text-secondary)', lineHeight: 1.45, marginBottom: '0.5rem' }}>
                Scheduling Data Management Engine: 17 collections, compound indexes, multi-tenant isolation with tenant-scoped query interceptors, and optimistic locking.
              </p>
              <div style={{ fontSize: '0.72rem', color: 'var(--color-text-muted)' }}>
                Datastore: <span style={{ color: isMongoConnected ? 'var(--color-success)' : 'var(--color-danger)', fontWeight: '600' }}>{healthData?.detail || healthData?.mongoStatus || 'MongoDB Atlas'}</span>
              </div>
            </div>
          </div>
        </div>

        {/* Footer info */}
        <div style={{ textAlign: 'right', paddingTop: '1rem', borderTop: '1px solid var(--color-border)' }}>
          <button onClick={onClose} className="btn-editorial-primary">
            Dismiss Diagnostics
          </button>
        </div>
      </div>
    </div>
  );
}