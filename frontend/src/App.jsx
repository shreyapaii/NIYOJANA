import React, { useState, useEffect } from 'react';
import { AuthProvider, useAuth } from './context/AuthContext';
import { fetchHealth } from './api/client';

// Authentication Experience Components
import AtcShaderCanvas from './components/auth/AtcShaderCanvas';
import LoginForm from './components/auth/LoginForm';
import SignupForm from './components/auth/SignupForm';
import ForgotPasswordForm from './components/auth/ForgotPasswordForm';
import ResetPasswordForm from './components/auth/ResetPasswordForm';

// Main Application Experience Components
import AppLayout from './components/layout/AppLayout';
import EducationWorkspaceView from './workspaces/education/EducationWorkspaceView';
import TransportationWorkspaceView from './workspaces/transportation/TransportationWorkspaceView';
import PersonalWorkspaceView from './workspaces/personal/PersonalWorkspaceView';

/**
 * Main Application Orchestrator
 * Switches seamlessly between:
 * 1. Cinematic Animated WebGL2 ATC Shader Auth Experience (Login, Signup, Forgot, Reset)
 * 2. Editorial, Sophisticated Multi-Workspace Platform (Education, Transportation, Personal)
 */
function AppContent() {
  const { isAuthenticated, authView, isInitializing } = useAuth();
  const [activeWorkspace, setActiveWorkspace] = useState('education'); // 'education' | 'transportation' | 'personal'
  const [healthData, setHealthData] = useState(null);
  const [healthStatus, setHealthStatus] = useState('idle'); // 'idle' | 'loading' | 'success' | 'error'

  const checkBackendHealth = async () => {
    setHealthStatus('loading');
    try {
      const data = await fetchHealth();
      setHealthData(data);
      setHealthStatus('success');
    } catch (err) {
      setHealthStatus('error');
    }
  };

  useEffect(() => {
    checkBackendHealth();
  }, []);

  // Sync workspace from URL hash if provided
  useEffect(() => {
    const handleHash = () => {
      const hash = window.location.hash.replace('#', '');
      if (['education', 'transportation', 'personal'].includes(hash)) {
        setActiveWorkspace(hash);
      }
    };
    handleHash();
    window.addEventListener('hashchange', handleHash);
    return () => window.removeEventListener('hashchange', handleHash);
  }, []);

  const handleSelectWorkspace = (wsId) => {
    setActiveWorkspace(wsId);
    window.location.hash = wsId;
  };

  // Brief initial session recovery state
  if (isInitializing) {
    return (
      <div
        style={{
          minHeight: '100vh',
          display: 'flex',
          alignItems: 'center',
          justifyContent: 'center',
          backgroundColor: '#0F0407',
          color: '#FAF7F2',
          fontFamily: 'var(--font-serif)',
          fontSize: '1.25rem',
        }}
      >
        Initializing NIYOJANA Environment...
      </div>
    );
  }

  // Visual Treatment 2: Cinematic WebGL2 ATC Shader Authentication Pages
  if (!isAuthenticated) {
    return (
      <div style={{ position: 'relative', minHeight: '100vh', width: '100%', maxWidth: '100vw', overflowX: 'hidden' }}>
        {/* Full-Screen Animated WebGL2 ATC Shader Canvas */}
        <AtcShaderCanvas />

        {/* Dynamic Glass Authentication Panels */}
        {authView === 'login' && <LoginForm />}
        {authView === 'signup' && <SignupForm />}
        {authView === 'forgot' && <ForgotPasswordForm />}
        {authView === 'reset' && <ResetPasswordForm />}
      </div>
    );
  }

  // Visual Treatment 1: Editorial & Sophisticated Main Application Experience
  return (
    <AppLayout
      activeWorkspace={activeWorkspace}
      onSelectWorkspace={handleSelectWorkspace}
      healthData={healthData}
      healthStatus={healthStatus}
      onRefreshHealth={checkBackendHealth}
    >
      {activeWorkspace === 'education' && <EducationWorkspaceView />}
      {activeWorkspace === 'transportation' && <TransportationWorkspaceView />}
      {activeWorkspace === 'personal' && <PersonalWorkspaceView />}
    </AppLayout>
  );
}

export default function App() {
  return (
    <AuthProvider>
      <AppContent />
    </AuthProvider>
  );
}