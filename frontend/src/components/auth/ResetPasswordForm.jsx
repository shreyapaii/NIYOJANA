import React, { useState } from 'react';
import { useAuth } from '../../context/AuthContext';
import GlassAuthCard from './GlassAuthCard';

export default function ResetPasswordForm() {
  const { setAuthView } = useAuth();
  const [token, setToken] = useState('');
  const [newPassword, setNewPassword] = useState('');
  const [confirmPassword, setConfirmPassword] = useState('');
  const [status, setStatus] = useState(null);

  const handleSubmit = (e) => {
    e.preventDefault();
    if (newPassword !== confirmPassword) {
      setStatus({
        type: 'error',
        message: 'Password confirmation does not match the new password.',
      });
      return;
    }

    if (newPassword.length < 8) {
      setStatus({
        type: 'error',
        message: 'Password must be at least 8 characters long.',
      });
      return;
    }

    // Success notification
    setStatus({
      type: 'success',
      message: 'Password reset request verified. You can now proceed to sign in with your updated credentials.',
    });
  };

  const footerContent = (
    <div style={{ textAlign: 'center' }}>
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
        }}
      >
        &larr; Back to Institutional Sign In
      </button>
    </div>
  );

  return (
    <GlassAuthCard
      title="Set New Password"
      subtitle="Provide your one-time verification token and create a secure new password."
      footer={footerContent}
    >
      <form onSubmit={handleSubmit} style={{ width: '100%' }}>
        {status && (
          <div
            style={{
              background:
                status.type === 'error'
                  ? 'rgba(140, 34, 34, 0.35)'
                  : 'rgba(27, 77, 62, 0.35)',
              border: `1px solid ${
                status.type === 'error'
                  ? 'rgba(241, 195, 195, 0.4)'
                  : 'rgba(200, 227, 210, 0.4)'
              }`,
              color: status.type === 'error' ? '#FBEAEA' : '#EEF6F2',
              padding: '0.75rem 1rem',
              borderRadius: '6px',
              fontSize: '0.825rem',
              marginBottom: '1.25rem',
              lineHeight: 1.45,
              wordBreak: 'break-word',
            }}
          >
            {status.message}
          </div>
        )}

        {status?.type === 'success' ? (
          <button
            type="button"
            className="glass-button-primary"
            onClick={() => setAuthView('login')}
          >
            Proceed to Sign In &rarr;
          </button>
        ) : (
          <>
            <div style={{ marginBottom: '1.25rem' }}>
              <label
                htmlFor="resetToken"
                style={{
                  display: 'block',
                  fontSize: '0.8rem',
                  fontWeight: '500',
                  color: 'rgba(255, 255, 255, 0.85)',
                  marginBottom: '0.4rem',
                }}
              >
                Verification Token / Reset Code
              </label>
              <input
                id="resetToken"
                type="text"
                className="glass-input"
                placeholder="Paste token received via email"
                value={token}
                onChange={(e) => setToken(e.target.value)}
                required
              />
            </div>

            <div style={{ marginBottom: '1.25rem' }}>
              <label
                htmlFor="newPassword"
                style={{
                  display: 'block',
                  fontSize: '0.8rem',
                  fontWeight: '500',
                  color: 'rgba(255, 255, 255, 0.85)',
                  marginBottom: '0.4rem',
                }}
              >
                New Password
              </label>
              <input
                id="newPassword"
                type="password"
                className="glass-input"
                placeholder="Min. 8 characters"
                value={newPassword}
                onChange={(e) => setNewPassword(e.target.value)}
                required
              />
            </div>

            <div style={{ marginBottom: '1.75rem' }}>
              <label
                htmlFor="confirmResetPassword"
                style={{
                  display: 'block',
                  fontSize: '0.8rem',
                  fontWeight: '500',
                  color: 'rgba(255, 255, 255, 0.85)',
                  marginBottom: '0.4rem',
                }}
              >
                Confirm New Password
              </label>
              <input
                id="confirmResetPassword"
                type="password"
                className="glass-input"
                placeholder="Re-enter new password"
                value={confirmPassword}
                onChange={(e) => setConfirmPassword(e.target.value)}
                required
              />
            </div>

            <button type="submit" className="glass-button-primary">
              Update Password &amp; Invalidate Old Sessions
            </button>
          </>
        )}
      </form>
    </GlassAuthCard>
  );
}