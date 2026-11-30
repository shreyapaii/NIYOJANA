import React, { useState } from 'react';
import Sidebar from './Sidebar';
import Topbar from './Topbar';
import SystemStatusModal from './SystemStatusModal';

/**
 * Editorial Application Layout
 * Provides a structured, editorial-style workspace container with persistent sidebar,
 * topbar breadcrumbs, and live Four-Engine diagnostics.
 */
export default function AppLayout({
  activeWorkspace,
  onSelectWorkspace,
  healthData,
  healthStatus,
  onRefreshHealth,
  children,
}) {
  const [systemModalOpen, setSystemModalOpen] = useState(false);

  const isMongoConnected = healthData?.mongoStatus === 'CONNECTED';

  return (
    <div style={{ display: 'flex', minHeight: '100vh', backgroundColor: 'var(--color-canvas)' }}>
      {/* Editorial Sidebar */}
      <Sidebar
        activeWorkspace={activeWorkspace}
        onSelectWorkspace={onSelectWorkspace}
        onOpenSystemModal={() => setSystemModalOpen(true)}
        isMongoConnected={isMongoConnected}
      />

      {/* Main Content Area */}
      <div style={{ flex: 1, display: 'flex', flexDirection: 'column', minWidth: 0 }}>
        <Topbar
          activeWorkspace={activeWorkspace}
          onOpenSystemModal={() => setSystemModalOpen(true)}
          healthData={healthData}
          healthStatus={healthStatus}
        />

        <main style={{ flex: 1, padding: '2rem 2.5rem', maxWidth: '1440px', width: '100%', margin: '0 auto' }}>
          {children}
        </main>

        {/* Editorial University Footer */}
        <footer
          style={{
            padding: '1.25rem 2.5rem',
            borderTop: '1px solid var(--color-border)',
            backgroundColor: 'var(--color-surface)',
            fontSize: '0.78rem',
            color: 'var(--color-text-muted)',
            display: 'flex',
            justifyContent: 'space-between',
            alignItems: 'center',
          }}
        >
          <div>
            <strong>NIYOJANA</strong> — Constraint-Based Educational and Transport Scheduling Integration
          </div>
          <div>
            Team 08 (Shreya Pai, Soundarya, Sanjana, Rajnish) • Guide: Santosh Pattar • Semester 5 Mini Project
          </div>
        </footer>
      </div>

      {/* System Status Diagnostic Modal */}
      <SystemStatusModal
        isOpen={systemModalOpen}
        onClose={() => setSystemModalOpen(false)}
        healthData={healthData}
        healthStatus={healthStatus}
        onRefresh={onRefreshHealth}
      />
    </div>
  );
}