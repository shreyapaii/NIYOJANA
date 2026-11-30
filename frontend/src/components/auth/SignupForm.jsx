import React, { useState } from 'react';
import { useAuth } from '../../context/AuthContext';
import GlassAuthCard from './GlassAuthCard';

export default function SignupForm() {
  const { setAuthView, rolesMetadata } = useAuth();
  const [fullName, setFullName] = useState('');
  const [email, setEmail] = useState('');
  const [username, setUsername] = useState('');
  const [institutionCode, setInstitutionCode] = useState('');
  const [role, setRole] = useState('STUDENT');
  const [password, setPassword] = useState('');
  const [confirmPassword, setConfirmPassword] = useState('');
  const [notice, setNotice] = useState(null);

  // Filter out SUPER_ADMIN — No public Super Admin registration permitted
  const allowedPublicRoles = Object.values(rolesMetadata).filter(
    (r) => r.key !== 'SUPER_ADMIN'
  );

  const handleSubmit = (e) => {
    e.preventDefault();
    if (password !== confirmPassword) {
      setNotice({
        type: 'error',
        message: 'Password confirmation does not match the entered password.',
      });
      return;
    }

    if (password.length < 8) {
      setNotice({
        type: 'error',
        message: 'Password must be at least 8 characters long.',
      });
      return;
    }

    // Backend Stage 4.1 implements Login, Refresh, and Logout. Public registration is scheduled for Stage 4.4.
    setNotice({
      type: 'info',
      message:
        'Registration request submitted. Note: Backend Stage 4.1 focuses on core authentication foundation (BCrypt verification, Session Family Refresh, Logout). Public user registration provisioning will be activated following Stage 4.4 approval. You can use existing provisioned accounts or the Evaluator Quick Access to sign in.',
    });
  };

  const footerContent = (
    <div>
      <span style={{ color: 'rgba(255, 255, 255, 0.65)' }}>Already have an institutional account? </span>
      <button
        type="button"
        onClick={() => setAuthView('login')}
        style={{
          background: 'none',
          border: 'none',
          color: 'rgba(212, 175, 122, 0.95)',
          fontSize: '0.825rem',
          cursor: 'pointer',
          padding: 0,
          fontWeight: '600',
        }}
      >
        Sign In &rarr;
      </button>
    </div>
  );

  return (
    <GlassAuthCard
      title="Create Institutional Account"
      subtitle="Register your academic or transportation identity in the NIYOJANA schedule network."
      footer={footerContent}
    >
      <form onSubmit={handleSubmit}>
        {notice && (
          <div
            style={{
              background:
                notice.type === 'error'
                  ? 'rgba(140, 34, 34, 0.35)'
                  : 'rgba(30, 58, 95, 0.45)',
              border: `1px solid ${
                notice.type === 'error'
                  ? 'rgba(241, 195, 195, 0.4)'
                  : 'rgba(198, 217, 236, 0.4)'
              }`,
              color: notice.type === 'error' ? '#FBEAEA' : '#EEF4FA',
              padding: '0.75rem 1rem',
              borderRadius: '6px',
              fontSize: '0.8rem',
              marginBottom: '1.25rem',
              lineHeight: 1.45,
            }}
          >
            {notice.message}
          </div>
        )}

        {/* Security Invariant Banner */}
        <div
          style={{
            background: 'rgba(212, 175, 122, 0.1)',
            border: '1px solid rgba(212, 175, 122, 0.25)',
            borderRadius: '6px',
            padding: '0.6rem 0.85rem',
            marginBottom: '1.25rem',
            fontSize: '0.72rem',
            color: 'rgba(255, 255, 255, 0.8)',
            lineHeight: 1.4,
          }}
        >
          <strong style={{ color: '#D4AF7A' }}>Security Invariant:</strong> Super Administrator accounts are strictly provisioned via system administrator configuration and cannot be created via public registration.
        </div>

        <div style={{ display: 'grid', gridTemplateColumns: 'repeat(2, 1fr)', gap: '0.75rem', marginBottom: '1rem' }}>
          <div>
            <label
              htmlFor="fullName"
              style={{
                display: 'block',
                fontSize: '0.75rem',
                fontWeight: '500',
                color: 'rgba(255, 255, 255, 0.85)',
                marginBottom: '0.35rem',
              }}
            >
              Full Name
            </label>
            <input
              id="fullName"
              type="text"
              className="glass-input"
              placeholder="Prof. / Dr. / First Last"
              value={fullName}
              onChange={(e) => setFullName(e.target.value)}
              required
            />
          </div>

          <div>
            <label
              htmlFor="username"
              style={{
                display: 'block',
                fontSize: '0.75rem',
                fontWeight: '500',
                color: 'rgba(255, 255, 255, 0.85)',
                marginBottom: '0.35rem',
              }}
            >
              Username
            </label>
            <input
              id="username"
              type="text"
              className="glass-input"
              placeholder="e.g. s_pai"
              value={username}
              onChange={(e) => setUsername(e.target.value)}
              required
            />
          </div>
        </div>

        <div style={{ marginBottom: '1rem' }}>
          <label
            htmlFor="email"
            style={{
              display: 'block',
              fontSize: '0.75rem',
              fontWeight: '500',
              color: 'rgba(255, 255, 255, 0.85)',
              marginBottom: '0.35rem',
            }}
          >
            Institutional Email (Globally Unique)
          </label>
          <input
            id="email"
            type="email"
            className="glass-input"
            placeholder="name@university.edu"
            value={email}
            onChange={(e) => setEmail(e.target.value)}
            required
          />
        </div>

        <div style={{ display: 'grid', gridTemplateColumns: 'repeat(2, 1fr)', gap: '0.75rem', marginBottom: '1rem' }}>
          <div>
            <label
              htmlFor="institutionCode"
              style={{
                display: 'block',
                fontSize: '0.75rem',
                fontWeight: '500',
                color: 'rgba(255, 255, 255, 0.85)',
                marginBottom: '0.35rem',
              }}
            >
              Institution Code
            </label>
            <input
              id="institutionCode"
              type="text"
              className="glass-input"
              placeholder="e.g. INST-PESU-01"
              value={institutionCode}
              onChange={(e) => setInstitutionCode(e.target.value)}
              required
            />
          </div>

          <div>
            <label
              htmlFor="role"
              style={{
                display: 'block',
                fontSize: '0.75rem',
                fontWeight: '500',
                color: 'rgba(255, 255, 255, 0.85)',
                marginBottom: '0.35rem',
              }}
            >
              Requested Role
            </label>
            <select
              id="role"
              className="glass-input"
              style={{ background: 'rgba(35, 18, 24, 0.95)' }}
              value={role}
              onChange={(e) => setRole(e.target.value)}
            >
              {allowedPublicRoles.map((r) => (
                <option key={r.key} value={r.key}>
                  {r.label}
                </option>
              ))}
            </select>
          </div>
        </div>

        <div style={{ display: 'grid', gridTemplateColumns: 'repeat(2, 1fr)', gap: '0.75rem', marginBottom: '1.5rem' }}>
          <div>
            <label
              htmlFor="signupPassword"
              style={{
                display: 'block',
                fontSize: '0.75rem',
                fontWeight: '500',
                color: 'rgba(255, 255, 255, 0.85)',
                marginBottom: '0.35rem',
              }}
            >
              Password
            </label>
            <input
              id="signupPassword"
              type="password"
              className="glass-input"
              placeholder="Min. 8 characters"
              value={password}
              onChange={(e) => setPassword(e.target.value)}
              required
            />
          </div>

          <div>
            <label
              htmlFor="confirmPassword"
              style={{
                display: 'block',
                fontSize: '0.75rem',
                fontWeight: '500',
                color: 'rgba(255, 255, 255, 0.85)',
                marginBottom: '0.35rem',
              }}
            >
              Confirm Password
            </label>
            <input
              id="confirmPassword"
              type="password"
              className="glass-input"
              placeholder="Confirm password"
              value={confirmPassword}
              onChange={(e) => setConfirmPassword(e.target.value)}
              required
            />
          </div>
        </div>

        <button type="submit" className="glass-button-primary">
          Submit Institutional Registration
        </button>
      </form>
    </GlassAuthCard>
  );
}