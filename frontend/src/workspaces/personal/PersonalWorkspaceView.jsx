import React, { useState } from 'react';
import { useAuth } from '../../context/AuthContext';

export default function PersonalWorkspaceView() {
  const { user } = useAuth();

  // Demonstration private commitments held in local component state for UI/UX testing
  const [events, setEvents] = useState([
    {
      id: 'pe-01',
      title: 'Doctor Appointment (Dental Clinic)',
      eventDate: '2026-12-03', // Thursday
      startTime: '14:30',
      endTime: '15:30',
      description: 'Annual dental checkup near Indiranagar',
      reminderMinutes: 30,
      clashWithAcademic: true,
      clashDetails: 'Simulated overlap with CS509 Web Tech Laboratory (14:00 – 16:00)',
    },
    {
      id: 'pe-02',
      title: 'IEEE Student Branch Executive Meeting',
      eventDate: '2026-12-02', // Wednesday
      startTime: '17:00',
      endTime: '18:30',
      description: 'Discuss upcoming Hackathon and Mini-Project exhibits',
      reminderMinutes: 15,
      clashWithAcademic: false,
      clashDetails: null,
    },
    {
      id: 'pe-03',
      title: 'GATE 2027 Algorithms Study Group',
      eventDate: '2026-12-05', // Saturday
      startTime: '10:00',
      endTime: '12:00',
      description: 'Review Dynamic Programming and NP-Completeness reductions',
      reminderMinutes: 15,
      clashWithAcademic: false,
      clashDetails: null,
    },
  ]);

  const [showAddModal, setShowAddModal] = useState(false);
  const [newTitle, setNewTitle] = useState('');
  const [newDate, setNewDate] = useState('2026-12-04');
  const [newStartTime, setNewStartTime] = useState('16:30');
  const [newEndTime, setNewEndTime] = useState('17:30');
  const [newDesc, setNewDesc] = useState('');

  const handleAddEvent = (e) => {
    e.preventDefault();
    if (!newTitle.trim()) return;

    const newEvt = {
      id: `pe-${Date.now()}`,
      title: newTitle.trim(),
      eventDate: newDate,
      startTime: newStartTime,
      endTime: newEndTime,
      description: newDesc.trim() || 'Personal schedule item',
      reminderMinutes: 15,
      clashWithAcademic: false,
      clashDetails: null,
    };

    setEvents([newEvt, ...events]);
    setNewTitle('');
    setNewDesc('');
    setShowAddModal(false);
  };

  const handleDeleteEvent = (id) => {
    setEvents(events.filter((e) => e.id !== id));
  };

  return (
    <div style={{ display: 'flex', flexDirection: 'column', gap: '1.5rem', width: '100%', minWidth: 0, overflowX: 'hidden' }}>
      {/* Demonstration Data Advisory Notice */}
      <div
        style={{
          background: 'var(--color-warning-bg)',
          border: '1px solid var(--color-warning-border)',
          borderRadius: '6px',
          padding: '0.85rem 1.25rem',
          display: 'flex',
          alignItems: 'flex-start',
          gap: '0.75rem',
          fontSize: '0.8rem',
          lineHeight: 1.45,
          color: 'var(--color-warning)',
          wordBreak: 'break-word',
        }}
      >
        <span className="badge badge-warning" style={{ flexShrink: 0, marginTop: '0.1rem' }}>
          LOCAL SESSION STATE
        </span>
        <div>
          <strong>Demonstration Calendar:</strong> The personal commitments and timetable clash alerts below are stored in local component state for interface evaluation. Live database operations against the MongoDB <code>personal_events</code> collection will be integrated in Phase 12 (Personal Workspace Engine).
        </div>
      </div>

      {/* Workspace Header */}
      <div className="editorial-card" style={{ width: '100%', minWidth: 0, boxSizing: 'border-box' }}>
        <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'flex-start', flexWrap: 'wrap', gap: '1rem' }}>
          <div style={{ minWidth: 0, flex: 1 }}>
            <div className="editorial-kicker" style={{ marginBottom: '0.25rem' }}>Independently Owned User Schedule</div>
            <h2 style={{ fontSize: 'clamp(1.35rem, 3.5vw, 1.75rem)', color: 'var(--color-text-primary)' }}>
              Personal Workspace &amp; Private Calendar
            </h2>
            <p className="editorial-caption" style={{ marginTop: '0.35rem' }}>
              Your private scheduling workspace strictly isolated from institutional records. Personal events remain entirely confidential while enabling local conflict checking against institutional timetables.
            </p>
          </div>

          <div>
            <button onClick={() => setShowAddModal(true)} className="btn-editorial-primary" style={{ whiteSpace: 'nowrap' }}>
              + New Private Event
            </button>
          </div>
        </div>

        {/* Privacy & Schema Invariant Notice */}
        <div
          style={{
            marginTop: '1.25rem',
            padding: '1rem 1.25rem',
            background: 'var(--color-canvas-subtle)',
            borderRadius: '6px',
            border: '1px solid var(--color-border)',
            display: 'flex',
            alignItems: 'flex-start',
            gap: '1rem',
            flexWrap: 'wrap',
          }}
        >
          <div
            style={{
              padding: '0.35rem 0.6rem',
              borderRadius: '4px',
              background: 'var(--color-burgundy-subtle)',
              color: 'var(--color-burgundy)',
              fontWeight: '700',
              fontSize: '0.78rem',
              whiteSpace: 'nowrap',
            }}
          >
            PRIVACY INVARIANT
          </div>
          <div style={{ fontSize: '0.78rem', color: 'var(--color-text-secondary)', lineHeight: 1.5, flex: 1, minWidth: '240px' }}>
            <strong>Strict Single-User Ownership:</strong> As verified in our Phase 3 DBMS design and Phase 4 review, the <code>personal_events</code> collection is partitioned strictly by <code>userId</code> and contains zero institutional keys (<code>no institutionId</code>). Institutional administrators, coordinators, and super administrators possess zero read access to these records.
          </div>
        </div>
      </div>

      {/* Events Grid & Conflict Detection */}
      <div className="editorial-card" style={{ padding: 0, overflow: 'hidden', width: '100%', minWidth: 0 }}>
        <div style={{ padding: '1.25rem 1.5rem', borderBottom: '1px solid var(--color-border)', display: 'flex', justifyContent: 'space-between', alignItems: 'center', flexWrap: 'wrap', gap: '0.75rem' }}>
          <div>
            <h3 style={{ fontSize: '1.15rem', color: 'var(--color-text-primary)' }}>
              Upcoming Private Commitments ({events.length})
            </h3>
            <span className="editorial-caption">
              Client-side conflict detection evaluated against institutional class timetable.
            </span>
          </div>
          <span className="badge badge-warning">SAMPLE DEMO STATE</span>
        </div>

        <div style={{ padding: '1.5rem' }}>
          <div style={{ display: 'grid', gridTemplateColumns: 'repeat(auto-fill, minmax(280px, 1fr))', gap: '1.25rem' }}>
            {events.map((evt) => (
              <div
                key={evt.id}
                style={{
                  background: 'var(--color-surface)',
                  border: `1px solid ${evt.clashWithAcademic ? 'var(--color-danger-border)' : 'var(--color-border)'}`,
                  borderRadius: '6px',
                  padding: '1.25rem',
                  display: 'flex',
                  flexDirection: 'column',
                  justifyContent: 'space-between',
                  boxShadow: 'var(--shadow-subtle)',
                  position: 'relative',
                  minWidth: 0,
                  boxSizing: 'border-box',
                }}
              >
                {/* Clash alert strip if overlapping */}
                {evt.clashWithAcademic && (
                  <div
                    style={{
                      background: 'var(--color-danger-bg)',
                      borderBottom: '1px solid var(--color-danger-border)',
                      margin: '-1.25rem -1.25rem 1rem -1.25rem',
                      padding: '0.45rem 1rem',
                      display: 'flex',
                      alignItems: 'center',
                      gap: '0.5rem',
                      fontSize: '0.72rem',
                      fontWeight: '600',
                      color: 'var(--color-danger)',
                      borderTopLeftRadius: '5px',
                      borderTopRightRadius: '5px',
                    }}
                  >
                    <span>⚠ SIMULATED ACADEMIC CLASH</span>
                  </div>
                )}

                <div>
                  <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'flex-start', marginBottom: '0.5rem', gap: '0.5rem', flexWrap: 'wrap' }}>
                    <h4 style={{ fontSize: '0.95rem', color: 'var(--color-text-primary)', fontWeight: '600', wordBreak: 'break-word', flex: 1 }}>
                      {evt.title}
                    </h4>
                    <span className="badge badge-neutral" style={{ fontFamily: 'var(--font-mono)', flexShrink: 0 }}>
                      {evt.startTime} – {evt.endTime}
                    </span>
                  </div>

                  <div style={{ fontSize: '0.75rem', color: 'var(--color-text-muted)', marginBottom: '0.75rem' }}>
                    Date: <strong>{evt.eventDate}</strong> &bull; Reminder: {evt.reminderMinutes} mins prior
                  </div>

                  {evt.description && (
                    <p style={{ fontSize: '0.8rem', color: 'var(--color-text-secondary)', lineHeight: 1.45, marginBottom: '0.75rem', wordBreak: 'break-word' }}>
                      {evt.description}
                    </p>
                  )}

                  {evt.clashWithAcademic && (
                    <div
                      style={{
                        padding: '0.5rem 0.75rem',
                        background: 'var(--color-danger-bg)',
                        borderRadius: '4px',
                        fontSize: '0.72rem',
                        color: 'var(--color-danger)',
                        marginBottom: '0.75rem',
                        lineHeight: 1.4,
                      }}
                    >
                      {evt.clashDetails}
                    </div>
                  )}
                </div>

                <div style={{ display: 'flex', justifyContent: 'flex-end', paddingTop: '0.75rem', borderTop: '1px solid var(--color-border-subtle)' }}>
                  <button
                    onClick={() => handleDeleteEvent(evt.id)}
                    style={{
                      background: 'none',
                      border: 'none',
                      color: 'var(--color-danger)',
                      fontSize: '0.72rem',
                      cursor: 'pointer',
                      padding: '0.2rem 0.5rem',
                    }}
                  >
                    Delete Event
                  </button>
                </div>
              </div>
            ))}
          </div>
        </div>
      </div>

      {/* Modal: Add New Personal Event */}
      {showAddModal && (
        <div
          style={{
            position: 'fixed',
            inset: 0,
            backgroundColor: 'rgba(28, 25, 23, 0.6)',
            zIndex: 100,
            display: 'flex',
            alignItems: 'center',
            justifyContent: 'center',
            padding: '1.5rem',
          }}
          onClick={() => setShowAddModal(false)}
        >
          <div
            className="editorial-card"
            style={{ width: '100%', maxWidth: '480px', padding: '2rem', boxSizing: 'border-box' }}
            onClick={(e) => e.stopPropagation()}
          >
            <div className="editorial-card-header">
              <div>
                <div className="editorial-kicker">Confidential Event Scheduling</div>
                <h3 style={{ fontSize: '1.35rem', color: 'var(--color-text-primary)' }}>New Private Event</h3>
              </div>
              <button onClick={() => setShowAddModal(false)} className="btn-editorial-subtle">
                &times;
              </button>
            </div>

            <form onSubmit={handleAddEvent}>
              <div className="form-group">
                <label className="form-label" htmlFor="evtTitle">
                  Event Title
                </label>
                <input
                  id="evtTitle"
                  type="text"
                  className="form-input"
                  placeholder="e.g. Off-Campus Seminar / Doctor Appointment"
                  value={newTitle}
                  onChange={(e) => setNewTitle(e.target.value)}
                  required
                />
              </div>

              <div className="form-group">
                <label className="form-label" htmlFor="evtDate">
                  Event Date
                </label>
                <input
                  id="evtDate"
                  type="date"
                  className="form-input"
                  value={newDate}
                  onChange={(e) => setNewDate(e.target.value)}
                  required
                />
              </div>

              <div style={{ display: 'grid', gridTemplateColumns: 'repeat(auto-fit, minmax(140px, 1fr))', gap: '0.75rem' }} className="form-group">
                <div>
                  <label className="form-label" htmlFor="evtStartTime">
                    Start Time
                  </label>
                  <input
                    id="evtStartTime"
                    type="time"
                    className="form-input"
                    value={newStartTime}
                    onChange={(e) => setNewStartTime(e.target.value)}
                    required
                  />
                </div>
                <div>
                  <label className="form-label" htmlFor="evtEndTime">
                    End Time
                  </label>
                  <input
                    id="evtEndTime"
                    type="time"
                    className="form-input"
                    value={newEndTime}
                    onChange={(e) => setNewEndTime(e.target.value)}
                    required
                  />
                </div>
              </div>

              <div className="form-group">
                <label className="form-label" htmlFor="evtDesc">
                  Description / Private Notes (Optional)
                </label>
                <textarea
                  id="evtDesc"
                  className="form-textarea"
                  rows={2}
                  placeholder="Private details (strictly isolated in personal_events)"
                  value={newDesc}
                  onChange={(e) => setNewDesc(e.target.value)}
                />
              </div>

              <div style={{ display: 'flex', justifyContent: 'flex-end', gap: '0.75rem', marginTop: '1.5rem', flexWrap: 'wrap' }}>
                <button
                  type="button"
                  onClick={() => setShowAddModal(false)}
                  className="btn-editorial-secondary"
                >
                  Cancel
                </button>
                <button type="submit" className="btn-editorial-primary">
                  Save to Demo Calendar
                </button>
              </div>
            </form>
          </div>
        </div>
      )}
    </div>
  );
}