import React from 'react';

/**
 * Refined Glass-Effect Authentication Card
 * 
 * Provides an atmospheric, translucent backdrop-filter panel with hairlines,
 * academic crest badge, and distinctive NIYOJANA branding.
 * Fully responsive with zero horizontal overflow on mobile screens.
 */
export default function GlassAuthCard({ title, subtitle, children, footer }) {
  return (
    <div
      style={{
        position: 'relative',
        zIndex: 1,
        minHeight: '100vh',
        width: '100%',
        maxWidth: '100vw',
        overflowX: 'hidden',
        display: 'flex',
        alignItems: 'center',
        justifyContent: 'center',
        padding: 'clamp(1rem, 4vw, 2rem)',
        boxSizing: 'border-box',
      }}
    >
      <div
        className="glass-panel"
        style={{
          width: '100%',
          maxWidth: 'min(460px, 100%)',
          borderRadius: '12px',
          padding: 'clamp(1.5rem, 5vw, 2.5rem) clamp(1.25rem, 4vw, 2.25rem)',
          color: '#FAF7F2',
          position: 'relative',
          overflow: 'hidden',
          boxSizing: 'border-box',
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
        <div style={{ textAlign: 'center', marginBottom: '1.75rem' }}>
          <div
            style={{
              display: 'inline-flex',
              alignItems: 'center',
              justifyContent: 'center',
              width: '42px',
              height: '42px',
              borderRadius: '8px',
              background: 'linear-gradient(135deg, rgba(114, 32, 49, 0.9) 0%, rgba(88, 24, 37, 0.95) 100%)',
              border: '1px solid rgba(197, 168, 128, 0.35)',
              boxShadow: '0 4px 12px rgba(0, 0, 0, 0.3)',
              marginBottom: '0.85rem',
            }}
          >
            <span
              style={{
                fontFamily: 'var(--font-serif)',
                fontSize: '1.35rem',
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
              fontSize: 'clamp(1.5rem, 5vw, 1.85rem)',
              fontWeight: '500',
              color: '#FFFFFF',
              letterSpacing: '-0.02em',
              marginBottom: '0.35rem',
              lineHeight: 1.2,
            }}
          >
            NIYOJANA
          </h1>

          <p
            style={{
              fontSize: '0.75rem',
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
          <div style={{ marginBottom: '1.5rem', textAlign: 'center' }}>
            {title && (
              <h2
                style={{
                  fontFamily: 'var(--font-serif)',
                  fontSize: 'clamp(1.15rem, 4vw, 1.35rem)',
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
                  fontSize: '0.8rem',
                  color: 'rgba(255, 255, 255, 0.6)',
                  lineHeight: 1.5,
                  wordBreak: 'break-word',
                }}
              >
                {subtitle}
              </p>
            )}
          </div>
        )}

        {/* Form Content */}
        <div style={{ width: '100%' }}>{children}</div>

        {/* Card Footer Links */}
        {footer && (
          <div
            style={{
              marginTop: '1.75rem',
              paddingTop: '1.25rem',
              borderTop: '1px solid rgba(255, 255, 255, 0.1)',
              textAlign: 'center',
              fontSize: '0.8rem',
              color: 'rgba(255, 255, 255, 0.65)',
            }}
          >
            {footer}
          </div>
        )}

        {/* Academic Accreditation Note */}
        <div
          style={{
            marginTop: '1.25rem',
            textAlign: 'center',
            fontSize: '0.68rem',
            color: 'rgba(255, 255, 255, 0.35)',
            letterSpacing: '0.02em',
            lineHeight: 1.35,
          }}
        >
          CSE-AI Team 08 &bull; Constraint Satisfaction Solver &amp; Multi-Engine Coordination
        </div>
      </div>
    </div>
  );
}