import React from 'react';

export default function PersonalWorkspaceView() {
  return (
    <div style={{ padding: '1.5rem', background: '#ffffff', borderRadius: '8px', border: '1px solid #e2e8f0' }}>
      <h3 style={{ fontSize: '1.125rem', fontWeight: '600', marginBottom: '0.5rem', color: '#1e293b' }}>
        Personal Workspace
      </h3>
      <p style={{ color: '#64748b', fontSize: '0.875rem', marginBottom: '1rem' }}>
        Independently owned user schedule (non-unique compound index on userId + eventDate). Strictly isolated from institutional records.
      </p>
      <div style={{ padding: '1rem', background: '#f8fafc', borderRadius: '6px', border: '1px dashed #cbd5e1' }}>
        <strong style={{ fontSize: '0.85rem' }}>Private Events Calendar</strong>
        <p style={{ fontSize: '0.75rem', color: '#64748b' }}>Awaiting Phase 12 initialization</p>
      </div>
    </div>
  );
}
