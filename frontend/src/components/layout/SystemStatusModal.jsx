import React from 'react';

/**
 * Four Engines Architecture & System Status Audit Modal
 * 
 * Provides an honest, technically rigorous runtime audit across the four core academic subjects:
 * - Engine 1: DAA / DSA (Academic Scheduling & Validation) -> STANDBY (Phases 8-10)
 * - Engine 2: Web Technology (Web Interaction & Workflow) -> PARTIAL (Stage 4.1 Auth Only)
 * - Engine 3: Operating Systems (Execution & Coordination) -> STANDBY (Phases 9 & 13)
 * - Engine 4: DBMS (Scheduling Data Management) -> ATLAS INITIALIZED (Phase 3 Completed)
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
        padding: 'clamp(1rem, 3vw, 2rem)',
      }}
      onClick={onClose}
    >
      <div
        className="editorial-card"
        style={{
          width: '100%',
          maxWidth: '740px',
          maxHeight: '90vh',
          overflowY: 'auto',
          boxShadow: 'var(--shadow-elevated)',
          padding: 'clamp(1.25rem, 4vw, 2rem)',
          position: 'relative',
          boxSizing: 'border-box',
        }}
        onClick={(e) => e.stopPropagation()}
      >
        {/* Header */}
        <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'flex-start', marginBottom: '1.25rem', paddingBottom: '0.85rem', borderBottom: '1px solid var(--color-border)', flexWrap: 'wrap', gap: '0.5rem' }}>
          <div>
            <div className="editorial-kicker" style={{ marginBottom: '0.25rem' }}>Rigorous Architecture Audit</div>
            <h2 style={{ fontSize: 'clamp(1.25rem, 4vw, 1.5rem)', color: 'var(--color-text-primary)' }}>Four-Engine Subject Status</h2>
            <p className="editorial-caption" style={{ marginTop: '0.25rem' }}>
              Transparent status report across DAA, Web Technology, Operating Systems, and DBMS.
            </p>
          </div>
          <button
            onClick={onClose}
            className="btn-editorial-subtle"
            style={{ fontSize: '1.4rem', lineHeight: 1, padding: '0.25rem 0.5rem' }}
            title="Close dialog"
          >
            &times;
          </button>
        </div>

        {/* Live Baseline Connection Card */}
        <div
          style={{
            background: isUp ? 'var(--color-success-bg)' : 'var(--color-danger-bg)',
            border: `1px solid ${isUp ? 'var(--color-success-border)' : 'var(--color-danger-border)'}`,
            borderRadius: '6px',
            padding: '1rem 1.25rem',
            marginBottom: '1.5rem',
          }}
        >
          <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', flexWrap: 'wrap', gap: '0.75rem' }}>
            <div>
              <div style={{ display: 'flex', alignItems: 'center', gap: '0.5rem' }}>
                <span
                  style={{
                    width: '9px',
                    height: '9px',
                    borderRadius: '50%',
                    backgroundColor: isUp ? 'var(--color-success)' : 'var(--color-danger)',
                    display: 'inline-block',
                    flexShrink: 0,
                  }}
                />
                <h4 style={{ color: isUp ? 'var(--color-success)' : 'var(--color-danger)', margin: 0, fontSize: '0.95rem' }}>
                  Backend Service: {healthData?.status || (healthStatus === 'loading' ? 'CHECKING...' : 'DISCONNECTED')}
                </h4>
              </div>
              <p style={{ fontSize: '0.78rem', color: 'var(--color-text-secondary)', marginTop: '0.35rem' }}>
                Spring Boot 3.3.5 &bull; Java {healthData?.javaVersion || '21'} &bull; Port: 8081 &bull; Probed: <code>/api/v1/health</code>
              </p>
            </div>
            <button
              onClick={onRefresh}
              className="btn-editorial-secondary"
              style={{ fontSize: '0.75rem', padding: '0.35rem 0.75rem' }}
            >
              Re-Probe Endpoint
            </button>
          </div>
        </div>

        {/* Four Engines Rigorous Breakdown */}
        <div style={{ marginBottom: '1.5rem' }}>
          <h4 style={{ fontSize: '0.85rem', marginBottom: '0.85rem', color: 'var(--color-text-primary)', textTransform: 'uppercase', letterSpacing: '0.06em' }}>
            Academic Subject Implementation Audit
          </h4>

          <div style={{ display: 'grid', gridTemplateColumns: 'repeat(auto-fit, minmax(280px, 1fr))', gap: '1rem' }}>
            {/* Engine 1: DAA / DSA */}
            <div style={{ background: 'var(--color-canvas-subtle)', padding: '1rem', borderRadius: '6px', border: '1px solid var(--color-border)' }}>
              <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '0.5rem', flexWrap: 'wrap', gap: '0.25rem' }}>
                <strong style={{ fontSize: '0.85rem', color: 'var(--color-burgundy)' }}>Engine 1: DAA / DSA</strong>
                <span className="badge badge-neutral">STANDBY (Phases 8–10)</span>
              </div>
              <p style={{ fontSize: '0.78rem', color: 'var(--color-text-secondary)', lineHeight: 1.45, marginBottom: '0.5rem' }}>
                Academic Scheduling &amp; Validation Engine: Backtracking, Arc Consistency (AC-3), MRV heuristics, and hard/soft constraint solvers.
              </p>
              <div style={{ fontSize: '0.72rem', color: 'var(--color-text-muted)', borderTop: '1px dashed var(--color-border)', paddingTop: '0.4rem' }}>
                Operational State: <strong style={{ color: 'var(--color-warning)' }}>Awaiting Phase 8 Solver Implementation</strong> (Data in UI is preview demo only).
              </div>
            </div>

            {/* Engine 2: Web Technology */}
            <div style={{ background: 'var(--color-canvas-subtle)', padding: '1rem', borderRadius: '6px', border: '1px solid var(--color-border)' }}>
              <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '0.5rem', flexWrap: 'wrap', gap: '0.25rem' }}>
                <strong style={{ fontSize: '0.85rem', color: 'var(--color-burgundy)' }}>Engine 2: Web Technology</strong>
                <span className="badge badge-info">STAGE 4.1 ACTIVE</span>
              </div>
              <p style={{ fontSize: '0.78rem', color: 'var(--color-text-secondary)', lineHeight: 1.45, marginBottom: '0.5rem' }}>
                Web Interaction &amp; Workflow Engine: Spring Security 6, stateless JWT access tokens, RFC 6265 HTTP-only cookies, and React 18 interface.
              </p>
              <div style={{ fontSize: '0.72rem', color: 'var(--color-text-muted)', borderTop: '1px dashed var(--color-border)', paddingTop: '0.4rem' }}>
                Operational State: <strong style={{ color: 'var(--color-success)' }}>Stage 4.1 Authentication Live</strong> (Interactive scheduling workflows pending Phase 7).
              </div>
            </div>

            {/* Engine 3: Operating Systems */}
            <div style={{ background: 'var(--color-canvas-subtle)', padding: '1rem', borderRadius: '6px', border: '1px solid var(--color-border)' }}>
              <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '0.5rem', flexWrap: 'wrap', gap: '0.25rem' }}>
                <strong style={{ fontSize: '0.85rem', color: 'var(--color-burgundy)' }}>Engine 3: Operating Systems</strong>
                <span className="badge badge-neutral">STANDBY (Phases 9 &amp; 13)</span>
              </div>
              <p style={{ fontSize: '0.78rem', color: 'var(--color-text-secondary)', lineHeight: 1.45, marginBottom: '0.5rem' }}>
                Execution &amp; Resource Coordination Engine: Custom thread pools, task decorators, distributed lock with fencing tokens, and timeout coordination.
              </p>
              <div style={{ fontSize: '0.72rem', color: 'var(--color-text-muted)', borderTop: '1px dashed var(--color-border)', paddingTop: '0.4rem' }}>
                Operational State: <strong style={{ color: 'var(--color-warning)' }}>Awaiting Phase 9 Concurrency Engine</strong> (Fencing data model verified in Phase 3).
              </div>
            </div>

            {/* Engine 4: DBMS */}
            <div style={{ background: 'var(--color-canvas-subtle)', padding: '1rem', borderRadius: '6px', border: '1px solid var(--color-border)' }}>
              <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '0.5rem', flexWrap: 'wrap', gap: '0.25rem' }}>
                <strong style={{ fontSize: '0.85rem', color: 'var(--color-burgundy)' }}>Engine 4: DBMS (MongoDB)</strong>
                <span className={`badge ${isMongoConnected ? 'badge-success' : 'badge-danger'}`}>
                  {isMongoConnected ? 'ATLAS CONNECTED' : 'DISCONNECTED'}
                </span>
              </div>
              <p style={{ fontSize: '0.78rem', color: 'var(--color-text-secondary)', lineHeight: 1.45, marginBottom: '0.5rem' }}>
                Scheduling Data Management Engine: 17 collections, compound indexes, multi-tenant isolation, and optimistic locking on MongoDB Atlas.
              </p>
              <div style={{ fontSize: '0.72rem', color: 'var(--color-text-muted)', borderTop: '1px dashed var(--color-border)', paddingTop: '0.4rem' }}>
                Operational State: <strong style={{ color: isMongoConnected ? 'var(--color-success)' : 'var(--color-danger)' }}>
                  {isMongoConnected ? 'Atlas Database & 17 Indexes Initialized' : 'Atlas Cluster Unreachable'}
                </strong> (Domain service repository binding scheduled for Phase 5).
              </div>
            </div>
          </div>
        </div>

        {/* Footer info */}
        <div style={{ textAlign: 'right', paddingTop: '0.85rem', borderTop: '1px solid var(--color-border)' }}>
          <button onClick={onClose} className="btn-editorial-primary" style={{ fontSize: '0.8rem' }}>
            Dismiss Audit
          </button>
        </div>
      </div>
    </div>
  );
}