import React, { useState, useEffect } from 'react';
import { fetchHealth } from './api/client';
import EducationWorkspaceView from './workspaces/education/EducationWorkspaceView';
import TransportationWorkspaceView from './workspaces/transportation/TransportationWorkspaceView';
import PersonalWorkspaceView from './workspaces/personal/PersonalWorkspaceView';

export default function App() {
  const [activeTab, setActiveTab] = useState('education');
  const [healthData, setHealthData] = useState(null);
  const [healthStatus, setHealthStatus] = useState('idle'); // 'idle' | 'loading' | 'success' | 'error'
  const [errorMessage, setErrorMessage] = useState('');

  const checkBackendHealth = async () => {
    setHealthStatus('loading');
    setErrorMessage('');
    try {
      const data = await fetchHealth();
      setHealthData(data);
      setHealthStatus('success');
    } catch (err) {
      setErrorMessage(err.message || 'Failed to connect to backend');
      setHealthStatus('error');
    }
  };

  useEffect(() => {
    checkBackendHealth();
  }, []);

  return (
    <div style={{ minHeight: '100vh', display: 'flex', flexDirection: 'column' }}>
      {/* Top Header */}
      <header style={{
        background: '#ffffff',
        borderBottom: '1px solid #e2e8f0',
        padding: '1rem 2rem',
        display: 'flex',
        justifyContent: 'space-between',
        alignItems: 'center'
      }}>
        <div>
          <div style={{ display: 'flex', alignItems: 'center', gap: '0.75rem' }}>
            <span style={{
              background: '#4338ca',
              color: '#ffffff',
              padding: '0.25rem 0.6rem',
              borderRadius: '6px',
              fontWeight: '700',
              fontSize: '1rem'
            }}>N</span>
            <h1 style={{ fontSize: '1.25rem', fontWeight: '700', color: '#0f172a' }}>NIYOJANA</h1>
          </div>
          <p style={{ fontSize: '0.8rem', color: '#64748b', marginTop: '0.2rem' }}>
            Constraint-Based Educational and Transport Scheduling Integration
          </p>
        </div>

        {/* Health Status Indicator */}
        <div style={{ display: 'flex', alignItems: 'center', gap: '0.75rem' }}>
          <div style={{
            display: 'flex',
            alignItems: 'center',
            gap: '0.5rem',
            padding: '0.4rem 0.8rem',
            borderRadius: '20px',
            fontSize: '0.8rem',
            fontWeight: '600',
            background: healthStatus === 'success' ? '#ecfdf5' : healthStatus === 'loading' ? '#fffbeb' : '#fef2f2',
            color: healthStatus === 'success' ? '#065f46' : healthStatus === 'loading' ? '#92400e' : '#991b1b',
            border: `1px solid ${healthStatus === 'success' ? '#a7f3d0' : healthStatus === 'loading' ? '#fde68a' : '#fecaca'}`
          }}>
            <span style={{
              width: '8px',
              height: '8px',
              borderRadius: '50%',
              backgroundColor: healthStatus === 'success' ? '#10b981' : healthStatus === 'loading' ? '#f59e0b' : '#ef4444'
            }}></span>
            <span>
              {healthStatus === 'success' && 'Backend Connected (Java 21)'}
              {healthStatus === 'loading' && 'Checking Backend...'}
              {healthStatus === 'error' && 'Backend Offline / Error'}
            </span>
          </div>

          <button onClick={checkBackendHealth} className="btn-secondary" style={{ fontSize: '0.75rem', padding: '0.4rem 0.75rem' }}>
            Refresh
          </button>
        </div>
      </header>

      {/* Main Content Area */}
      <main style={{ flex: 1, padding: '2rem', maxWidth: '1200px', margin: '0 auto', width: '100%' }}>
        
        {/* Backend Health Check Details Card */}
        <section style={{
          background: '#ffffff',
          borderRadius: '8px',
          border: '1px solid #e2e8f0',
          padding: '1.25rem',
          marginBottom: '1.5rem',
          boxShadow: '0 1px 3px rgba(0,0,0,0.05)'
        }}>
          <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '0.75rem' }}>
            <h2 style={{ fontSize: '1rem', fontWeight: '600', color: '#1e293b' }}>
              Phase 2 Baseline Verification: Health-Check Endpoint
            </h2>
            <span style={{ fontSize: '0.75rem', color: '#64748b' }}>Endpoint: <code>GET /api/v1/health</code></span>
          </div>

          {healthStatus === 'loading' && (
            <p style={{ fontSize: '0.875rem', color: '#64748b' }}>Contacting Spring Boot backend service...</p>
          )}

          {healthStatus === 'error' && (
            <div style={{ background: '#fef2f2', border: '1px solid #fecaca', padding: '0.75rem', borderRadius: '6px' }}>
              <p style={{ color: '#991b1b', fontSize: '0.875rem', fontWeight: '500' }}>Error connecting to backend:</p>
              <p style={{ color: '#b91c1c', fontSize: '0.8rem', marginTop: '0.25rem', fontFamily: 'monospace' }}>{errorMessage}</p>
              <p style={{ color: '#64748b', fontSize: '0.75rem', marginTop: '0.5rem' }}>
                Ensure the Spring Boot backend application is running on port 8080.
              </p>
            </div>
          )}

          {healthStatus === 'success' && healthData && (
            <div style={{ display: 'grid', gridTemplateColumns: 'repeat(auto-fit, minmax(220px, 1fr))', gap: '0.75rem' }}>
              <div style={{ background: '#f8fafc', padding: '0.75rem', borderRadius: '6px', border: '1px solid #f1f5f9' }}>
                <span style={{ fontSize: '0.75rem', color: '#64748b', textTransform: 'uppercase' }}>Service Status</span>
                <p style={{ fontSize: '0.95rem', fontWeight: '600', color: '#065f46' }}>{healthData.status}</p>
              </div>
              <div style={{ background: '#f8fafc', padding: '0.75rem', borderRadius: '6px', border: '1px solid #f1f5f9' }}>
                <span style={{ fontSize: '0.75rem', color: '#64748b', textTransform: 'uppercase' }}>Application</span>
                <p style={{ fontSize: '0.95rem', fontWeight: '600', color: '#1e293b' }}>{healthData.application} v{healthData.version}</p>
              </div>
              <div style={{ background: '#f8fafc', padding: '0.75rem', borderRadius: '6px', border: '1px solid #f1f5f9' }}>
                <span style={{ fontSize: '0.75rem', color: '#64748b', textTransform: 'uppercase' }}>Backend Runtime</span>
                <p style={{ fontSize: '0.95rem', fontWeight: '600', color: '#1e293b' }}>Java {healthData.javaVersion} / {healthData.framework}</p>
              </div>
              <div style={{ background: '#f8fafc', padding: '0.75rem', borderRadius: '6px', border: '1px solid #f1f5f9' }}>
                <span style={{ fontSize: '0.75rem', color: '#64748b', textTransform: 'uppercase' }}>MongoDB Connectivity</span>
                <p style={{ fontSize: '0.95rem', fontWeight: '600', color: healthData.mongoStatus === 'CONNECTED' ? '#065f46' : '#d97706' }}>
                  {healthData.mongoStatus}
                </p>
              </div>
            </div>
          )}
        </section>

        {/* Workspace Navigation Tabs */}
        <div style={{ display: 'flex', gap: '0.5rem', marginBottom: '1.5rem', borderBottom: '1px solid #e2e8f0', paddingBottom: '0.5rem' }}>
          <button
            onClick={() => setActiveTab('education')}
            style={{
              padding: '0.5rem 1rem',
              background: activeTab === 'education' ? '#4338ca' : 'transparent',
              color: activeTab === 'education' ? '#ffffff' : '#64748b',
              fontWeight: '600',
              borderBottom: activeTab === 'education' ? '2px solid #4338ca' : 'none'
            }}
          >
            1. Education Workspace
          </button>
          <button
            onClick={() => setActiveTab('transportation')}
            style={{
              padding: '0.5rem 1rem',
              background: activeTab === 'transportation' ? '#4338ca' : 'transparent',
              color: activeTab === 'transportation' ? '#ffffff' : '#64748b',
              fontWeight: '600'
            }}
          >
            2. Transportation Workspace
          </button>
          <button
            onClick={() => setActiveTab('personal')}
            style={{
              padding: '0.5rem 1rem',
              background: activeTab === 'personal' ? '#4338ca' : 'transparent',
              color: activeTab === 'personal' ? '#ffffff' : '#64748b',
              fontWeight: '600'
            }}
          >
            3. Personal Workspace
          </button>
        </div>

        {/* Workspace View Container */}
        <div>
          {activeTab === 'education' && <EducationWorkspaceView />}
          {activeTab === 'transportation' && <TransportationWorkspaceView />}
          {activeTab === 'personal' && <PersonalWorkspaceView />}
        </div>

        {/* Four Engines Architecture Status Bar */}
        <section style={{ marginTop: '2rem', padding: '1rem', background: '#f8fafc', borderRadius: '8px', border: '1px solid #e2e8f0' }}>
          <h4 style={{ fontSize: '0.85rem', fontWeight: '600', color: '#475569', marginBottom: '0.75rem', textTransform: 'uppercase' }}>
            Four-Engine Architecture Alignment
          </h4>
          <div style={{ display: 'grid', gridTemplateColumns: 'repeat(auto-fit, minmax(220px, 1fr))', gap: '0.75rem', fontSize: '0.75rem' }}>
            <div style={{ background: '#ffffff', padding: '0.75rem', borderRadius: '6px', border: '1px solid #e2e8f0' }}>
              <strong>Engine 1 (DAA)</strong>
              <p style={{ color: '#64748b' }}>Academic Scheduling & Validation Engine</p>
            </div>
            <div style={{ background: '#ffffff', padding: '0.75rem', borderRadius: '6px', border: '1px solid #e2e8f0' }}>
              <strong>Engine 2 (Web Tech)</strong>
              <p style={{ color: '#64748b' }}>Web Interaction & Workflow Engine</p>
            </div>
            <div style={{ background: '#ffffff', padding: '0.75rem', borderRadius: '6px', border: '1px solid #e2e8f0' }}>
              <strong>Engine 3 (OS)</strong>
              <p style={{ color: '#64748b' }}>Execution & Resource Coordination</p>
            </div>
            <div style={{ background: '#ffffff', padding: '0.75rem', borderRadius: '6px', border: '1px solid #e2e8f0' }}>
              <strong>Engine 4 (DBMS)</strong>
              <p style={{ color: '#64748b' }}>Scheduling Data Management Engine</p>
            </div>
          </div>
        </section>

      </main>

      {/* Footer */}
      <footer style={{
        padding: '1rem 2rem',
        borderTop: '1px solid #e2e8f0',
        background: '#ffffff',
        textAlign: 'center',
        fontSize: '0.75rem',
        color: '#64748b'
      }}>
        NIYOJANA — Team 08 (Shreya Pai, Soundarya, Sanjana, Rajnish) • Guide: Santosh Pattar • Semester 5 Mini Project
      </footer>
    </div>
  );
}
