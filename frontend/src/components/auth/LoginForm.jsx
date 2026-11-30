import React, { useState } from 'react';
import { useAuth } from '../../context/AuthContext';
import GlassAuthCard from './GlassAuthCard';

export default function LoginForm() {
  const { login, setAuthView, setDemoSession, rolesMetadata } = useAuth();
  const [usernameOrEmail, setUsernameOrEmail] = useState('');
  const [password, setPassword] = useState('');
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');
  const [showDemoRoles, setShowDemoRoles] = useState(false);

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError('');
    if (!usernameOrEmail.trim() || !password.trim()) {
      setError('Please provide your username or institutional email and password.');
      return;
    }

    setLoading(true);
    try {
      await login(usernameOrEmail.trim(), password.trim());
    } catch (err) {
      setError(err.message || 'Authentication failed. Please verify credentials.');
    } finally {
      setLoading(false);
    }
  };

  const footerContent = (
    <div style={{ display: 'flex', flexDirection: 'column', gap: '0.75rem' }}>
      <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
        <button
          type="button"
          onClick={() => setAuthView('forgot')}
          style={{
            background: 'none',
            border: 'none',
            color: 'rgba(212, 175, 122, 0.9)',
            fontSize: '0.825rem',
            cursor: 'pointer',
            padding: 0,
            textDecoration: 'none',
          }}
          onMouseEnter={(e) => (e.target.style.textDecoration = 'underline')}
          onMouseLeave={(e) => (e.target.style.textDecoration = 'none')}
        >
          Forgot password?
        </button>

        <button
          type="button"
          onClick={() => setAuthView('signup')}
          style={{
            background: 'none',
            border: 'none',
            color: '#FFFFFF',
            fontSize: '0.825rem',
            cursor: 'pointer',
            padding: 0,
            fontWeight: '600',
            textDecoration: 'none',
          }}
          onMouseEnter={(e) => (e.target.style.textDecoration = 'underline')}
          onMouseLeave={(e) => (e.target.style.textDecoration = 'none')}
        >
          Register New Account &rarr;
        </button>
      </div>

      {/* Evaluator Quick Access Toggle */}
      <div style={{ marginTop: '0.5rem', paddingTop: '0.75rem', borderTop: '1px dashed rgba(255, 255, 255, 0.15)' }}>
        <button
          type="button"
          onClick={() => setShowDemoRoles(!showDemoRoles)}
          style={{
            background: 'rgba(255, 255, 255, 0.08)',
            border: '1px solid rgba(255, 255, 255, 0.18)',
            color: '#FAF7F2',
            padding: '0.4rem 0.8rem',
            borderRadius: '4px',
            fontSize: '0.75rem',
            cursor: 'pointer',
            width: '100%',
          }}
        >
          {showDemoRoles ? 'Hide Evaluator Quick Access ▲' : '⚡ Evaluator Role Quick Access (Academic Preview) ▼'}
        </button>

        {showDemoRoles && (
          <div style={{ marginTop: '0.75rem', display: 'grid', gridTemplateColumns: 'repeat(2, 1fr)', gap: '0.4rem' }}>
            {Object.values(rolesMetadata).map((role) => (
              <button
                key={role.key}
                type="button"
                onClick={() => setDemoSession(role.key)}
                style={{
                  background: 'rgba(88, 24, 37, 0.45)',
                  border: '1px solid rgba(197, 168, 128, 0.3)',
                  color: '#FAF7F2',
                  padding: '0.4rem 0.5rem',
                  borderRadius: '4px',
                  fontSize: '0.72rem',
                  textAlign: 'left',
                  cursor: 'pointer',
                  overflow: 'hidden',
                  textOverflow: 'ellipsis',
                  whiteSpace: 'nowrap',
                }}
                title={role.description}
              >
                {role.label}
              </button>
            ))}
          </div>
        )}
      </div>
    </div>
  );

  return (
    <GlassAuthCard
      title="Institutional Sign In"
      subtitle="Access your academic scheduling, transport allocation, or personal timetable workspace."
      footer={footerContent}
    >
      <form onSubmit={handleSubmit}>
        {error && (
          <div
            style={{
              background: 'rgba(140, 34, 34, 0.35)',
              border: '1px solid rgba(241, 195, 195, 0.4)',
              color: '#FBEAEA',
              padding: '0.75rem 1rem',
              borderRadius: '6px',
              fontSize: '0.825rem',
              marginBottom: '1.25rem',
              lineHeight: 1.4,
            }}
          >
            {error}
          </div>
        )}

        <div style={{ marginBottom: '1.25rem' }}>
          <label
            htmlFor="usernameOrEmail"
            style={{
              display: 'block',
              fontSize: '0.8rem',
              fontWeight: '500',
              color: 'rgba(255, 255, 255, 0.85)',
              marginBottom: '0.4rem',
              letterSpacing: '0.02em',
            }}
          >
            Username or Email Address
          </label>
          <input
            id="usernameOrEmail"
            type="text"
            className="glass-input"
            placeholder="e.g. j.doe@institution.edu or coordinator_01"
            value={usernameOrEmail}
            onChange={(e) => setUsernameOrEmail(e.target.value)}
            disabled={loading}
            autoComplete="username"
            required
          />
        </div>

        <div style={{ marginBottom: '1.75rem' }}>
          <label
            htmlFor="password"
            style={{
              display: 'block',
              fontSize: '0.8rem',
              fontWeight: '500',
              color: 'rgba(255, 255, 255, 0.85)',
              marginBottom: '0.4rem',
              letterSpacing: '0.02em',
            }}
          >
            Password
          </label>
          <input
            id="password"
            type="password"
            className="glass-input"
            placeholder="••••••••••••"
            value={password}
            onChange={(e) => setPassword(e.target.value)}
            disabled={loading}
            autoComplete="current-password"
            required
          />
        </div>

        <button type="submit" className="glass-button-primary" disabled={loading}>
          {loading ? 'Authenticating with Backend...' : 'Sign In to NIYOJANA'}
        </button>
      </form>
    </GlassAuthCard>
  );
}