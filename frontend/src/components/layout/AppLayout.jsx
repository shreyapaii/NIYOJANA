import React, { useState } from 'react';
import Sidebar from './Sidebar';
import Topbar from './Topbar';
import SystemStatusModal from './SystemStatusModal';

/**
 * Editorial Application Layout
 * Provides a structured, editorial-style workspace container with responsive sidebar,
 * topbar breadcrumbs, and live Four-Engine diagnostics.
 */
export default function AppLayout({
  activeWorkspace,
  onSelectWorkspace,
  healthData,
  healthStatus,
  onRefreshHealth,
  onReplayPreloader,
  isExperimentActive = true,
  onToggleExperiment,
  children,
}) {
  const [systemModalOpen, setSystemModalOpen] = useState(false);
  const [mobileSidebarOpen, setMobileSidebarOpen] = useState(false);

  const isMongoConnected = healthData?.mongoStatus === 'CONNECTED';

  return (
    <div
      style={{
        display: 'flex',
        minHeight: '100vh',
        width: '100%',
        maxWidth: '100vw',
        overflowX: 'hidden',
        backgroundColor: 'var(--color-canvas)',
      }}
    >
      {/* Editorial Sidebar */}
      <Sidebar
        activeWorkspace={activeWorkspace}
        onSelectWorkspace={onSelectWorkspace}
        onOpenSystemModal={() => setSystemModalOpen(true)}
        isMongoConnected={isMongoConnected}
        isOpen={mobileSidebarOpen}
        onClose={() => setMobileSidebarOpen(false)}
        isExperimentActive={isExperimentActive}
      />

      {/* Main Content Area */}
      <div
        style={{
          flex: 1,
          display: 'flex',
          flexDirection: 'column',
          minWidth: 0,
          maxWidth: '100%',
          overflowX: 'hidden',
        }}
      >
        <Topbar
          activeWorkspace={activeWorkspace}
          onOpenSystemModal={() => setSystemModalOpen(true)}
          onToggleMobileSidebar={() => setMobileSidebarOpen(!mobileSidebarOpen)}
          healthData={healthData}
          healthStatus={healthStatus}
          onReplayPreloader={onReplayPreloader}
          isExperimentActive={isExperimentActive}
          onToggleExperiment={onToggleExperiment}
        />

        <main
          style={{
            flex: 1,
            padding: activeWorkspace === 'welcome' ? 0 : 'clamp(1rem, 3vw, 2rem)',
            maxWidth: activeWorkspace === 'welcome' ? '100%' : '1440px',
            width: '100%',
            margin: '0 auto',
            minWidth: 0,
            boxSizing: 'border-box',
          }}
        >
          {children}
        </main>

        {/* Editorial University Footer */}
        <footer
          style={{
            padding: '1rem clamp(1rem, 3vw, 2rem)',
            borderTop: '1px solid var(--color-border)',
            backgroundColor: 'var(--color-surface)',
            fontSize: '0.75rem',
            color: 'var(--color-text-muted)',
            display: 'flex',
            justifyContent: 'space-between',
            alignItems: 'center',
            flexWrap: 'wrap',
            gap: '0.5rem',
          }}
        >
          <div>
            <strong>NIYOJANA</strong> — Constraint-Based Educational and Transport Scheduling Integration
          </div>
          <div>
            Team 08 (Shreya Pai, Soundarya, Sanjana, Rajnish) &bull; Semester 5 Mini Project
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