import React, { useState, useEffect } from 'react';
import { useAuth } from '../../context/AuthContext';
import {
  apiGetPersonalEvents,
  apiCreatePersonalEvent,
  apiDeletePersonalEvent,
  apiListTimetables,
} from '../../api/client';

export default function PersonalWorkspaceView() {
  const { accessToken, user } = useAuth();

  const [events, setEvents] = useState([]);
  const [timetables, setTimetables] = useState([]);
  const [isLoading, setIsLoading] = useState(true);
  const [errorMsg, setErrorMsg] = useState(null);
  const [successMsg, setSuccessMsg] = useState(null);

  // Form / Modal
  const [showAddModal, setShowAddModal] = useState(false);
  const [newTitle, setNewTitle] = useState('');
  const [newDate, setNewDate] = useState(new Date().toISOString().split('T')[0]);
  const [newStartTime, setNewStartTime] = useState('14:30');
  const [newEndTime, setNewEndTime] = useState('15:30');
  const [newDesc, setNewDesc] = useState('');
  const [newReminder, setNewReminder] = useState(15);

  const loadEvents = async () => {
    setIsLoading(true);
    setErrorMsg(null);
    try {
      const [userEvents, ttList] = await Promise.all([
        apiGetPersonalEvents(accessToken).catch(() => []),
        apiListTimetables({}, accessToken).catch(() => []),
      ]);
      setEvents(Array.isArray(userEvents) ? userEvents : []);
      setTimetables(Array.isArray(ttList) ? ttList : []);
    } catch (err) {
      setErrorMsg(err.message || 'Failed to load personal events');
    } finally {
      setIsLoading(false);
    }
  };

  useEffect(() => {
    loadEvents();
  }, [accessToken]);

  const handleCreateEvent = async (e) => {
    e.preventDefault();
    try {
      await apiCreatePersonalEvent({
        title: newTitle,
        description: newDesc,
        eventDate: newDate,
        startTime: newStartTime,
        endTime: newEndTime,
        reminderMinutes: Number(newReminder),
      }, accessToken);

      setSuccessMsg(`Personal event '${newTitle}' saved.`);
      setShowAddModal(false);
      setNewTitle('');
      setNewDesc('');
      loadEvents();
    } catch (err) {
      setErrorMsg(err.message);
    }
  };

  const handleDeleteEvent = async (id) => {
    try {
      await apiDeletePersonalEvent(id, accessToken);
      setSuccessMsg('Personal event deleted.');
      loadEvents();
    } catch (err) {
      setErrorMsg(err.message);
    }
  };

  return (
    <div style={{ padding: '1.5rem', maxWidth: '1200px', margin: '0 auto' }}>
      {/* Header */}
      <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '1.5rem', flexWrap: 'wrap', gap: '1rem' }}>
        <div>
          <h1 style={{ fontFamily: 'var(--font-serif)', fontSize: '2rem', color: 'var(--color-burgundy)', margin: 0 }}>
            Personal Workspace
          </h1>
          <p style={{ color: 'var(--color-text-muted)', fontSize: '0.95rem', marginTop: '0.25rem' }}>
            Private Commitments, Schedule Sync & Autonomous Conflict Intelligence
          </p>
        </div>

        <button
          onClick={() => setShowAddModal(true)}
          style={{
            padding: '0.6rem 1.25rem',
            backgroundColor: 'var(--color-burgundy)',
            color: '#fff',
            borderRadius: '6px',
            border: 'none',
            fontWeight: 600,
            cursor: 'pointer',
          }}
        >
          + Add Commitment
        </button>
      </div>

      {/* Security Invariant Callout */}
      <div
        style={{
          padding: '1rem',
          backgroundColor: 'var(--color-canvas-subtle)',
          borderRadius: '8px',
          border: '1px solid var(--color-border)',
          marginBottom: '1.5rem',
          fontSize: '0.875rem',
        }}
      >
        <span style={{ fontWeight: 600, color: 'var(--color-burgundy)' }}>Strict Isolation Invariant: </span>
        Personal commitments belong exclusively to your user ID ({user?.id || 'Authenticated User'}).
        Zero institutional administrator access is granted to your private records.
      </div>

      {/* Notifications */}
      {successMsg && (
        <div style={{ padding: '0.75rem 1rem', marginBottom: '1rem', backgroundColor: 'var(--color-success-bg)', color: 'var(--color-success)', border: '1px solid var(--color-success-border)', borderRadius: '6px' }}>
          {successMsg}
        </div>
      )}
      {errorMsg && (
        <div style={{ padding: '0.75rem 1rem', marginBottom: '1rem', backgroundColor: 'var(--color-danger-bg)', color: 'var(--color-danger)', border: '1px solid var(--color-danger-border)', borderRadius: '6px' }}>
          {errorMsg}
        </div>
      )}

      {/* Events List */}
      <div style={{ display: 'flex', flexDirection: 'column', gap: '1rem' }}>
        {events.length === 0 ? (
          <div style={{ padding: '3rem', textAlign: 'center', backgroundColor: 'var(--color-surface)', borderRadius: '8px', border: '1px solid var(--color-border)' }}>
            <p style={{ color: 'var(--color-text-muted)', margin: 0 }}>No personal commitments logged yet.</p>
          </div>
        ) : (
          events.map((evt) => (
            <div
              key={evt.id}
              style={{
                backgroundColor: 'var(--color-surface)',
                padding: '1.25rem',
                borderRadius: '8px',
                border: '1px solid var(--color-border)',
                display: 'flex',
                justifyContent: 'space-between',
                alignItems: 'center',
                flexWrap: 'wrap',
                gap: '1rem',
              }}
            >
              <div>
                <div style={{ display: 'flex', alignItems: 'center', gap: '0.75rem' }}>
                  <h3 style={{ margin: 0, fontSize: '1.1rem', color: 'var(--color-text-primary)' }}>{evt.title}</h3>
                  <span style={{ fontSize: '0.75rem', padding: '0.2rem 0.5rem', borderRadius: '4px', backgroundColor: 'var(--color-canvas-subtle)', color: 'var(--color-text-secondary)', fontWeight: 600 }}>
                    {evt.eventDate}
                  </span>
                </div>
                <div style={{ fontSize: '0.85rem', color: 'var(--color-brass)', marginTop: '0.25rem', fontWeight: 600 }}>
                  ⏰ {evt.startTime} – {evt.endTime} ({evt.reminderMinutes}m reminder)
                </div>
                {evt.description && (
                  <p style={{ margin: '0.4rem 0 0 0', fontSize: '0.875rem', color: 'var(--color-text-secondary)' }}>
                    {evt.description}
                  </p>
                )}
              </div>

              <button
                onClick={() => handleDeleteEvent(evt.id)}
                style={{
                  padding: '0.4rem 0.8rem',
                  backgroundColor: 'var(--color-canvas-subtle)',
                  color: 'var(--color-danger)',
                  border: '1px solid var(--color-border)',
                  borderRadius: '4px',
                  fontSize: '0.8rem',
                  fontWeight: 600,
                  cursor: 'pointer',
                }}
              >
                Delete
              </button>
            </div>
          ))
        )}
      </div>

      {/* Modal: Add Commitment */}
      {showAddModal && (
        <div style={{ position: 'fixed', inset: 0, backgroundColor: 'rgba(0,0,0,0.5)', display: 'flex', alignItems: 'center', justifyContent: 'center', zIndex: 100 }}>
          <div style={{ backgroundColor: 'var(--color-surface)', padding: '2rem', borderRadius: '8px', width: '440px', maxWidth: '90%' }}>
            <h3 style={{ margin: '0 0 1rem 0', fontFamily: 'var(--font-serif)', color: 'var(--color-burgundy)' }}>Add Personal Commitment</h3>
            <form onSubmit={handleCreateEvent}>
              <div style={{ marginBottom: '1rem' }}>
                <label style={{ display: 'block', fontSize: '0.85rem', marginBottom: '0.25rem' }}>Title</label>
                <input
                  type="text"
                  required
                  placeholder="e.g. Doctor Appointment"
                  value={newTitle}
                  onChange={(e) => setNewTitle(e.target.value)}
                  style={{ width: '100%', padding: '0.5rem', borderRadius: '4px', border: '1px solid var(--color-border)' }}
                />
              </div>
              <div style={{ marginBottom: '1rem' }}>
                <label style={{ display: 'block', fontSize: '0.85rem', marginBottom: '0.25rem' }}>Event Date</label>
                <input
                  type="date"
                  required
                  value={newDate}
                  onChange={(e) => setNewDate(e.target.value)}
                  style={{ width: '100%', padding: '0.5rem', borderRadius: '4px', border: '1px solid var(--color-border)' }}
                />
              </div>
              <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: '1rem', marginBottom: '1rem' }}>
                <div>
                  <label style={{ display: 'block', fontSize: '0.85rem', marginBottom: '0.25rem' }}>Start Time (HH:mm)</label>
                  <input
                    type="text"
                    pattern="^(?:[01]\d|2[0-3]):[0-5]\d$"
                    required
                    value={newStartTime}
                    onChange={(e) => setNewStartTime(e.target.value)}
                    style={{ width: '100%', padding: '0.5rem', borderRadius: '4px', border: '1px solid var(--color-border)' }}
                  />
                </div>
                <div>
                  <label style={{ display: 'block', fontSize: '0.85rem', marginBottom: '0.25rem' }}>End Time (HH:mm)</label>
                  <input
                    type="text"
                    pattern="^(?:[01]\d|2[0-3]):[0-5]\d$"
                    required
                    value={newEndTime}
                    onChange={(e) => setNewEndTime(e.target.value)}
                    style={{ width: '100%', padding: '0.5rem', borderRadius: '4px', border: '1px solid var(--color-border)' }}
                  />
                </div>
              </div>
              <div style={{ marginBottom: '1rem' }}>
                <label style={{ display: 'block', fontSize: '0.85rem', marginBottom: '0.25rem' }}>Description</label>
                <textarea
                  rows="2"
                  value={newDesc}
                  onChange={(e) => setNewDesc(e.target.value)}
                  style={{ width: '100%', padding: '0.5rem', borderRadius: '4px', border: '1px solid var(--color-border)' }}
                />
              </div>
              <div style={{ display: 'flex', justifyContent: 'flex-end', gap: '0.5rem', marginTop: '1.5rem' }}>
                <button
                  type="button"
                  onClick={() => setShowAddModal(false)}
                  style={{ padding: '0.5rem 1rem', background: 'none', border: '1px solid var(--color-border)', borderRadius: '4px', cursor: 'pointer' }}
                >
                  Cancel
                </button>
                <button
                  type="submit"
                  style={{ padding: '0.5rem 1rem', backgroundColor: 'var(--color-burgundy)', color: '#fff', border: 'none', borderRadius: '4px', fontWeight: 600, cursor: 'pointer' }}
                >
                  Save Commitment
                </button>
              </div>
            </form>
          </div>
        </div>
      )}
    </div>
  );
}
