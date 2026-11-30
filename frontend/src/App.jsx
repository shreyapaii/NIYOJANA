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

// 21st.dev Design System Experiment Components
import HeroComponent from './components/ui/hero';
import PrismCometPreloader from './components/ui/prism-comet-preloader';

/**
 * Main Application Orchestrator
 * Switches seamlessly between:
 * 1. Cinematic Animated WebGL2 ATC Shader Auth Experience (Login, Signup, Forgot, Reset)
 * 2. 21st.dev Prism Comet WebGL Preloader Gate on Login
 * 3. 21st.dev BASE CLUB Hero Authenticated Welcome Screen
 * 4. Editorial, Sophisticated Multi-Workspace Platform (Education, Transportation, Personal)
 */
function AppContent() {
  const { isAuthenticated, authView, isInitializing, user, activeRole } = useAuth();

  // 21st.dev Design System Experiment State (Reversible via UI toggle / localStorage)
  const [isExperimentActive, setIsExperimentActive] = useState(() => {
    return localStorage.getItem('niyojana_21st_experiment') !== 'false';
  });
  const [showPreloader, setShowPreloader] = useState(false);
  const [hasShownInitialPreloader, setHasShownInitialPreloader] = useState(false);

  const [activeWorkspace, setActiveWorkspace] = useState(() => {
    const hash = window.location.hash.replace('#', '');
    if (['welcome', 'education', 'transportation', 'personal'].includes(hash)) {
      return hash;
    }
    return localStorage.getItem('niyojana_21st_experiment') !== 'false' ? 'welcome' : 'education';
  });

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

  // Trigger cinematic preloader gate upon login if experiment is active
  useEffect(() => {
    if (isAuthenticated && isExperimentActive && !hasShownInitialPreloader) {
      setShowPreloader(true);
      setHasShownInitialPreloader(true);
    }
  }, [isAuthenticated, isExperimentActive, hasShownInitialPreloader]);

  // Sync workspace from URL hash if provided
  useEffect(() => {
    const handleHash = () => {
      const hash = window.location.hash.replace('#', '');
      if (['welcome', 'education', 'transportation', 'personal'].includes(hash)) {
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

  const handleToggleExperiment = () => {
    const next = !isExperimentActive;
    setIsExperimentActive(next);
    localStorage.setItem('niyojana_21st_experiment', String(next));
    if (!next) {
      if (activeWorkspace === 'welcome') {
        setActiveWorkspace('education');
        window.location.hash = 'education';
      }
      setShowPreloader(false);
    } else {
      setActiveWorkspace('welcome');
      window.location.hash = 'welcome';
      setShowPreloader(true);
    }
  };

  const handleReplayPreloader = () => {
    setShowPreloader(true);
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

  // 21st.dev Prism Comet Preloader Gate Transition (Active during post-login transition or on replay)
  if (showPreloader && isExperimentActive) {
    return (
      <PrismCometPreloader
        word="NIYOJANA"
        caption="Four Autonomous Engines · One Integrated Platform"
        durationMs={4500}
        onComplete={() => setShowPreloader(false)}
      />
    );
  }

  // Visual Treatment 1: Main Application Experience (with BASE CLUB Hero Welcome Screen & Workspaces)
  return (
    <AppLayout
      activeWorkspace={activeWorkspace}
      onSelectWorkspace={handleSelectWorkspace}
      healthData={healthData}
      healthStatus={healthStatus}
      onRefreshHealth={checkBackendHealth}
      onReplayPreloader={handleReplayPreloader}
      isExperimentActive={isExperimentActive}
      onToggleExperiment={handleToggleExperiment}
    >
      {activeWorkspace === 'welcome' && isExperimentActive && (
        <HeroComponent
          onSelectWorkspace={handleSelectWorkspace}
          onReplayPreloader={handleReplayPreloader}
          currentUser={user}
          currentRole={activeRole}
        />
      )}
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