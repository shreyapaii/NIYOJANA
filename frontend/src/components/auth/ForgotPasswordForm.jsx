import React, { useState } from 'react';
import { useAuth } from '../../context/AuthContext';
import GlassAuthCard from './GlassAuthCard';

export default function ForgotPasswordForm() {
  const { setAuthView } = useAuth();
  const [email, setEmail] = useState('');
  const [submitted, setSubmitted] = useState(false);

  const handleSubmit = (e) => {
    e.preventDefault();
    if (email.trim()) {
      setSubmitted(true);
    }
  };

  const footerContent = (
    <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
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
        &larr; Return to Sign In
      </button>

      <button
        type="button"
        onClick={() => setAuthView('reset')}
        style={{
          background: 'none',
          border: 'none',
          color: '#FFFFFF',
          fontSize: '0.825rem',
          cursor: 'pointer',
          padding: 0,
        }}
      >
        Have a reset token? &rarr;
      </button>
    </div>
  );

  return (
    <GlassAuthCard
      title="Reset Password"
      subtitle="Enter your verified institutional email to receive cryptographic password reset credentials."
      footer={footerContent}
    >
      {submitted ? (
        <div style={{ textAlign: 'center', padding: '1rem 0' }}>
          <div
            style={{
              background: 'rgba(27, 77, 62, 0.35)',
              border: '1px solid rgba(200, 227, 210, 0.4)',
              color: '#EEF6F2',
              padding: '1rem',
              borderRadius: '6px',
              fontSize: '0.85rem',
              lineHeight: 1.5,
              marginBottom: '1.5rem',
            }}
          >
            Password reset instructions dispatched to <strong style={{ color: '#FFFFFF' }}>{email}</strong>. Please check your institutional inbox for the one-time reset token.
          </div>

          <button
            type="button"
            className="glass-button-primary"
            onClick={() => setAuthView('reset')}
          >
            Proceed to Enter Reset Token &rarr;
          </button>
        </div>
      ) : (
        <form onSubmit={handleSubmit}>
          <div style={{ marginBottom: '1.5rem' }}>
            <label
              htmlFor="forgotEmail"
              style={{
                display: 'block',
                fontSize: '0.8rem',
                fontWeight: '500',
                color: 'rgba(255, 255, 255, 0.85)',
                marginBottom: '0.4rem',
              }}
            >
              Registered Institutional Email
            </label>
            <input
              id="forgotEmail"
              type="email"
              className="glass-input"
              placeholder="e.g. faculty.member@university.edu"
              value={email}
              onChange={(e) => setEmail(e.target.value)}
              required
            />
          </div>

          <button type="submit" className="glass-button-primary">
            Send Reset Instructions
          </button>
        </form>
      )}
    </GlassAuthCard>
  );
}