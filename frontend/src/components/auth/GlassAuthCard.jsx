import React from 'react';

/**
 * Refined Glass-Effect Authentication Card
 * 
 * Provides an atmospheric, translucent backdrop-filter panel with hairlines,
 * academic crest badge, and distinctive NIYOJANA branding.
 */
export default function GlassAuthCard({ title, subtitle, children, footer }) {
  return (
    <div
      style={{
        position: 'relative',
        zIndex: 1,
        minHeight: '100vh',
        width: '100vw',
        display: 'flex',
        alignItems: 'center',
        justifyContent: 'center',
        padding: '2rem 1rem',
        boxSizing: 'border-box',
      }}
    >
      <div
        className="glass-panel"
        style={{
          width: '100%',
          maxWidth: '460px',
          borderRadius: '12px',
          padding: '2.5rem 2.25rem',
          color: '#FAF7F2',
          position: 'relative',
          overflow: 'hidden',
        }}
      >
        {/* Subtle Brass Accent Line at Top */}
        <div
          style={{
            position: 'absolute',
            top: 0,
            left: 0,
            right: 0,
            height: '2px',
            background: 'linear-gradient(90deg, transparent 0%, #C5A880 50%, transparent 100%)',
          }}
        />

        {/* Brand Header */}
        <div style={{ textAlign: 'center', marginBottom: '2rem' }}>
          <div
            style={{
              display: 'inline-flex',
              alignItems: 'center',
              justifyContent: 'center',
              width: '44px',
              height: '44px',
              borderRadius: '8px',
              background: 'linear-gradient(135deg, rgba(114, 32, 49, 0.9) 0%, rgba(88, 24, 37, 0.95) 100%)',
              border: '1px solid rgba(197, 168, 128, 0.35)',
              boxShadow: '0 4px 12px rgba(0, 0, 0, 0.3)',
              marginBottom: '1rem',
            }}
          >
            <span
              style={{
                fontFamily: 'var(--font-serif)',
                fontSize: '1.4rem',
                fontWeight: '600',
                color: '#FAF7F2',
              }}
            >
              N
            </span>
          </div>

          <h1
            style={{
              fontFamily: 'var(--font-serif)',
              fontSize: '1.85rem',
              fontWeight: '500',
              color: '#FFFFFF',
              letterSpacing: '-0.02em',
              marginBottom: '0.35rem',
            }}
          >
            NIYOJANA
          </h1>

          <p
            style={{
              fontSize: '0.78rem',
              color: 'rgba(255, 255, 255, 0.65)',
              letterSpacing: '0.04em',
              textTransform: 'uppercase',
              fontWeight: '500',
              lineHeight: 1.4,
            }}
          >
            Academic &amp; Transport Scheduling Platform
          </p>
        </div>

        {/* Card Title & Subtitle */}
        {(title || subtitle) && (
          <div style={{ marginBottom: '1.75rem', textAlign: 'center' }}>
            {title && (
              <h2
                style={{
                  fontFamily: 'var(--font-serif)',
                  fontSize: '1.35rem',
                  color: '#FFFFFF',
                  fontWeight: '500',
                  marginBottom: '0.35rem',
                }}
              >
                {title}
              </h2>
            )}
            {subtitle && (
              <p
                style={{
                  fontSize: '0.825rem',
                  color: 'rgba(255, 255, 255, 0.6)',
                  lineHeight: 1.5,
                }}
              >
                {subtitle}
              </p>
            )}
          </div>
        )}

        {/* Form Content */}
        <div>{children}</div>

        {/* Card Footer Links */}
        {footer && (
          <div
            style={{
              marginTop: '2rem',
              paddingTop: '1.25rem',
              borderTop: '1px solid rgba(255, 255, 255, 0.1)',
              textAlign: 'center',
              fontSize: '0.825rem',
              color: 'rgba(255, 255, 255, 0.65)',
            }}
          >
            {footer}
          </div>
        )}

        {/* Academic Accreditation Note */}
        <div
          style={{
            marginTop: '1.5rem',
            textAlign: 'center',
            fontSize: '0.7rem',
            color: 'rgba(255, 255, 255, 0.35)',
            letterSpacing: '0.02em',
          }}
        >
          CSE-AI Team 08 • Constraint Satisfaction Solver &amp; Multi-Engine Coordination
        </div>
      </div>
    </div>
  );
}