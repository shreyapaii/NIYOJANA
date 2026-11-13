import React from 'react';

export default function EducationWorkspaceView() {
  return (
    <div style={{ padding: '1.5rem', background: '#ffffff', borderRadius: '8px', border: '1px solid #e2e8f0' }}>
      <h3 style={{ fontSize: '1.125rem', fontWeight: '600', marginBottom: '0.5rem', color: '#1e293b' }}>
        Education Workspace
      </h3>
      <p style={{ color: '#64748b', fontSize: '0.875rem', marginBottom: '1rem' }}>
        Manages academic resources, teachers, classrooms, classes, natural-language constraint proposals,
        and post-generation validation.
      </p>
      <div style={{ display: 'grid', gridTemplateColumns: 'repeat(auto-fit, minmax(200px, 1fr))', gap: '1rem' }}>
        <div style={{ padding: '1rem', background: '#f8fafc', borderRadius: '6px', border: '1px dashed #cbd5e1' }}>
          <strong style={{ fontSize: '0.85rem' }}>Engine 1: DAA Solver & Validator</strong>
          <p style={{ fontSize: '0.75rem', color: '#64748b' }}>Awaiting Phase 5 initialization</p>
        </div>
        <div style={{ padding: '1rem', background: '#f8fafc', borderRadius: '6px', border: '1px dashed #cbd5e1' }}>
          <strong style={{ fontSize: '0.85rem' }}>Engine 2: Constraint Review Flow</strong>
          <p style={{ fontSize: '0.75rem', color: '#64748b' }}>Awaiting Phase 7 initialization</p>
        </div>
      </div>
    </div>
  );
}
