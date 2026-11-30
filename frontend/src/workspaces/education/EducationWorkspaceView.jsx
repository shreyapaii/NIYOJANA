import React, { useState } from 'react';
import { useAuth } from '../../context/AuthContext';

export default function EducationWorkspaceView() {
  const { activeRole } = useAuth();
  const [selectedClass, setSelectedClass] = useState('CSE-5A');
  const [showConstraintModal, setShowConstraintModal] = useState(false);
  const [proposalText, setProposalText] = useState('');
  const [proposalSubmitted, setProposalSubmitted] = useState(false);

  // Enforce approved 6 roles: SUPER_ADMIN, INSTITUTION_ADMIN, TEACHER, STUDENT, TRANSPORT_COORDINATOR, DRIVER
  const canEditSchedule = ['SUPER_ADMIN', 'INSTITUTION_ADMIN'].includes(activeRole);
  const isTeacher = activeRole === 'TEACHER';

  // Academic Days & Time Slots
  const days = ['Monday', 'Tuesday', 'Wednesday', 'Thursday', 'Friday'];
  const timeSlots = [
    { id: 'p1', time: '09:00 – 10:00', label: 'Period 1' },
    { id: 'p2', time: '10:00 – 11:00', label: 'Period 2' },
    { id: 'break1', time: '11:00 – 11:15', label: 'Morning Tea', isBreak: true },
    { id: 'p3', time: '11:15 – 12:15', label: 'Period 3' },
    { id: 'p4', time: '12:15 – 01:15', label: 'Period 4' },
    { id: 'lunch', time: '01:15 – 02:00', label: 'Lunch Interval', isBreak: true },
    { id: 'p5', time: '02:00 – 03:00', label: 'Period 5' },
    { id: 'p6', time: '03:00 – 04:00', label: 'Period 6' },
  ];

  // Hardcoded demonstration schedule matrix for algorithmic layout visualization
  const demoScheduleData = {
    Monday: {
      p1: { code: 'CS501', title: 'Algorithms (DAA)', room: 'LH-201', teacher: 'Dr. V. Rao', type: 'lecture' },
      p2: { code: 'CS502', title: 'Operating Systems', room: 'LH-201', teacher: 'Prof. K. Sharma', type: 'lecture' },
      p3: { code: 'CS503', title: 'DBMS Architecture', room: 'LH-201', teacher: 'Dr. A. Verma', type: 'lecture' },
      p4: { code: 'CS504', title: 'Web Technologies', room: 'LH-201', teacher: 'Prof. S. Pattar', type: 'lecture' },
      p5: { code: 'CS505', title: 'DAA Laboratory', room: 'Lab-3 (40 Cap)', teacher: 'Dr. V. Rao / TA', type: 'lab', span: 2 },
    },
    Tuesday: {
      p1: { code: 'CS502', title: 'Operating Systems', room: 'LH-201', teacher: 'Prof. K. Sharma', type: 'lecture' },
      p2: { code: 'CS503', title: 'DBMS Architecture', room: 'LH-201', teacher: 'Dr. A. Verma', type: 'lecture' },
      p3: { code: 'CS501', title: 'Algorithms (DAA)', room: 'LH-201', teacher: 'Dr. V. Rao', type: 'lecture' },
      p4: { code: 'CS506', title: 'Discrete Math II', room: 'LH-201', teacher: 'Dr. P. Deshmukh', type: 'lecture' },
      p5: { code: 'CS507', title: 'DBMS Laboratory', room: 'Lab-1 (45 Cap)', teacher: 'Dr. A. Verma / TA', type: 'lab', span: 2 },
    },
    Wednesday: {
      p1: { code: 'CS504', title: 'Web Technologies', room: 'LH-201', teacher: 'Prof. S. Pattar', type: 'lecture' },
      p2: { code: 'CS501', title: 'Algorithms (DAA)', room: 'LH-201', teacher: 'Dr. V. Rao', type: 'lecture' },
      p3: { code: 'CS502', title: 'Operating Systems', room: 'LH-201', teacher: 'Prof. K. Sharma', type: 'lecture' },
      p4: { code: 'CS503', title: 'DBMS Architecture', room: 'LH-201', teacher: 'Dr. A. Verma', type: 'lecture' },
      p5: { code: 'CS508', title: 'Technical Seminar', room: 'Sem-Hall B', teacher: 'Faculty Panel', type: 'seminar' },
      p6: { code: 'LIB', title: 'Library & Research', room: 'Central Lib', teacher: 'Self Directed', type: 'study' },
    },
    Thursday: {
      p1: { code: 'CS503', title: 'DBMS Architecture', room: 'LH-201', teacher: 'Dr. A. Verma', type: 'lecture' },
      p2: { code: 'CS504', title: 'Web Technologies', room: 'LH-201', teacher: 'Prof. S. Pattar', type: 'lecture' },
      p3: { code: 'CS506', title: 'Discrete Math II', room: 'LH-201', teacher: 'Dr. P. Deshmukh', type: 'lecture' },
      p4: { code: 'CS501', title: 'Algorithms (DAA)', room: 'LH-201', teacher: 'Dr. V. Rao', type: 'lecture' },
      p5: { code: 'CS509', title: 'Web Tech Laboratory', room: 'Web-Lab (40 Cap)', teacher: 'Prof. S. Pattar / TA', type: 'lab', span: 2 },
    },
    Friday: {
      p1: { code: 'CS502', title: 'Operating Systems', room: 'LH-201', teacher: 'Prof. K. Sharma', type: 'lecture' },
      p2: { code: 'CS504', title: 'Web Technologies', room: 'LH-201', teacher: 'Prof. S. Pattar', type: 'lecture' },
      p3: { code: 'CS506', title: 'Discrete Math II', room: 'LH-201', teacher: 'Dr. P. Deshmukh', type: 'lecture' },
      p4: { code: 'CS501', title: 'Tutorial / Problem Solving', room: 'LH-201', teacher: 'Dr. V. Rao', type: 'tutorial' },
      p5: { code: 'CS510', title: 'OS Kernel Laboratory', room: 'Lab-2 (40 Cap)', teacher: 'Prof. K. Sharma / TA', type: 'lab', span: 2 },
    },
  };

  const handleProposeConstraint = (e) => {
    e.preventDefault();
    if (proposalText.trim()) {
      setProposalSubmitted(true);
      setTimeout(() => {
        setProposalSubmitted(false);
        setProposalText('');
        setShowConstraintModal(false);
      }, 2500);
    }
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
          DEMONSTRATION PREVIEW
        </span>
        <div>
          <strong>Algorithmic Model Simulation:</strong> The timetable schedules, classroom allocations, and constraint parameters below are pre-computed sample demonstration datasets for UI/UX verification. Dynamic query retrieval and live solver persistence will be connected in Phase 5 (Repositories) and Phase 8 (Engine 1 DAA Solver).
        </div>
      </div>

      {/* Workspace Header & Class Selector */}
      <div className="editorial-card" style={{ width: '100%', minWidth: 0, boxSizing: 'border-box' }}>
        <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'flex-start', flexWrap: 'wrap', gap: '1rem' }}>
          <div style={{ minWidth: 0, flex: 1 }}>
            <div className="editorial-kicker" style={{ marginBottom: '0.25rem' }}>Engine 1 (DAA) &bull; CSP Solver Interface</div>
            <h2 style={{ fontSize: 'clamp(1.35rem, 3.5vw, 1.75rem)', color: 'var(--color-text-primary)' }}>
              Curriculum Timetable &amp; Classroom Allocation
            </h2>
            <p className="editorial-caption" style={{ marginTop: '0.35rem' }}>
              Multi-variable Constraint Satisfaction solver design enforcing zero teacher collisions, room capacity bounds, and transit coordination.
            </p>
          </div>

          <div style={{ display: 'flex', alignItems: 'center', gap: '0.75rem', flexWrap: 'wrap' }}>
            <div style={{ display: 'flex', alignItems: 'center', gap: '0.5rem' }}>
              <label htmlFor="classSelect" style={{ fontSize: '0.8rem', fontWeight: '600', color: 'var(--color-text-secondary)', whiteSpace: 'nowrap' }}>
                Academic Class:
              </label>
              <select
                id="classSelect"
                className="form-select"
                style={{ width: 'auto', minWidth: '130px', padding: '0.45rem 0.75rem', fontSize: '0.825rem' }}
                value={selectedClass}
                onChange={(e) => setSelectedClass(e.target.value)}
              >
                <option value="CSE-5A">CSE — 5A (Core)</option>
                <option value="CSE-5B">CSE — 5B (Core)</option>
                <option value="AI-5A">AI&amp;ML — 5A</option>
              </select>
            </div>

            {canEditSchedule && (
              <button
                onClick={() => setShowConstraintModal(true)}
                className="btn-editorial-primary"
                style={{ whiteSpace: 'nowrap' }}
              >
                + Propose Constraint
              </button>
            )}

            {isTeacher && (
              <button
                onClick={() => alert('Faculty Slot Swap Request will be activated in Phase 8.')}
                className="btn-editorial-secondary"
                style={{ whiteSpace: 'nowrap' }}
              >
                Request Slot Swap
              </button>
            )}
          </div>
        </div>

        {/* Structural Metrics Ribbon */}
        <div
          style={{
            display: 'grid',
            gridTemplateColumns: 'repeat(auto-fit, minmax(180px, 1fr))',
            gap: '1rem',
            marginTop: '1.25rem',
            paddingTop: '1.25rem',
            borderTop: '1px solid var(--color-border-subtle)',
          }}
        >
          <div style={{ minWidth: 0 }}>
            <span className="editorial-caption">Simulated Allocated Hours</span>
            <div style={{ fontSize: '1.25rem', fontWeight: '600', color: 'var(--color-burgundy)', fontFamily: 'var(--font-serif)', marginTop: '0.15rem' }}>
              30 Periods <span style={{ fontSize: '0.75rem', color: 'var(--color-text-muted)', fontFamily: 'var(--font-sans)', fontWeight: '400' }}>/ 36 Available</span>
            </div>
          </div>

          <div style={{ minWidth: 0 }}>
            <span className="editorial-caption">Simulated Hard Constraints</span>
            <div style={{ fontSize: '1.25rem', fontWeight: '600', color: 'var(--color-success)', fontFamily: 'var(--font-serif)', marginTop: '0.15rem' }}>
              18 Rules <span style={{ fontSize: '0.75rem', color: 'var(--color-success)', fontFamily: 'var(--font-sans)', fontWeight: '500' }}>&bull; Zero Clashes</span>
            </div>
          </div>

          <div style={{ minWidth: 0 }}>
            <span className="editorial-caption">Simulated Soft Heuristic Score</span>
            <div style={{ fontSize: '1.25rem', fontWeight: '600', color: 'var(--color-brass)', fontFamily: 'var(--font-serif)', marginTop: '0.15rem' }}>
              94.2% <span style={{ fontSize: '0.75rem', color: 'var(--color-text-muted)', fontFamily: 'var(--font-sans)', fontWeight: '400' }}>Heuristic Fit</span>
            </div>
          </div>

          <div style={{ minWidth: 0 }}>
            <span className="editorial-caption">Transit Bus Departure Sync</span>
            <div style={{ fontSize: '1.25rem', fontWeight: '600', color: 'var(--color-text-primary)', fontFamily: 'var(--font-serif)', marginTop: '0.15rem' }}>
              16:15 Departure <span style={{ fontSize: '0.75rem', color: 'var(--color-success)', fontFamily: 'var(--font-sans)', fontWeight: '500' }}>&bull; 15m Buffer</span>
            </div>
          </div>
        </div>
      </div>

      {/* Timetable Master Grid */}
      <div className="editorial-card" style={{ padding: 0, overflow: 'hidden', width: '100%', minWidth: 0 }}>
        <div style={{ padding: '1.25rem 1.5rem', borderBottom: '1px solid var(--color-border)', display: 'flex', justifyContent: 'space-between', alignItems: 'center', flexWrap: 'wrap', gap: '0.75rem' }}>
          <div>
            <h3 style={{ fontSize: '1.15rem', color: 'var(--color-text-primary)' }}>
              Weekly Academic Schedule &bull; {selectedClass}
            </h3>
            <span className="editorial-caption">
              Pre-computed demonstration layout for faculty availability and lecture hall allocations.
            </span>
          </div>
          <span className="badge badge-warning">SAMPLE DEMO DATASET</span>
        </div>

        <div className="editorial-table-container" style={{ border: 'none', borderRadius: 0, width: '100%', overflowX: 'auto' }}>
          <table className="editorial-table" style={{ minWidth: '850px' }}>
            <thead>
              <tr>
                <th style={{ width: '110px' }}>Day</th>
                {timeSlots.map((slot) => (
                  <th key={slot.id} style={{ textAlign: 'center', minWidth: slot.isBreak ? '75px' : '140px' }}>
                    <div>{slot.label}</div>
                    <div style={{ fontSize: '0.68rem', fontWeight: '400', color: 'var(--color-text-muted)', textTransform: 'none', marginTop: '0.15rem' }}>
                      {slot.time}
                    </div>
                  </th>
                ))}
              </tr>
            </thead>
            <tbody>
              {days.map((day) => {
                const daySchedule = demoScheduleData[day] || {};

                return (
                  <tr key={day}>
                    <td style={{ fontWeight: '600', color: 'var(--color-burgundy)', backgroundColor: 'var(--color-canvas-subtle)', borderRight: '1px solid var(--color-border)' }}>
                      {day}
                    </td>

                    {/* Period 1 */}
                    <td>
                      {daySchedule.p1 && (
                        <div style={{ background: 'var(--color-canvas)', border: '1px solid var(--color-border)', borderRadius: '4px', padding: '0.45rem 0.55rem' }}>
                          <div style={{ fontWeight: '600', color: 'var(--color-burgundy)', fontSize: '0.8rem' }}>{daySchedule.p1.code}</div>
                          <div style={{ fontSize: '0.75rem', color: 'var(--color-text-primary)', marginTop: '0.1rem' }}>{daySchedule.p1.title}</div>
                          <div style={{ fontSize: '0.68rem', color: 'var(--color-text-muted)', marginTop: '0.2rem' }}>
                            {daySchedule.p1.room} &bull; {daySchedule.p1.teacher}
                          </div>
                        </div>
                      )}
                    </td>

                    {/* Period 2 */}
                    <td>
                      {daySchedule.p2 && (
                        <div style={{ background: 'var(--color-canvas)', border: '1px solid var(--color-border)', borderRadius: '4px', padding: '0.45rem 0.55rem' }}>
                          <div style={{ fontWeight: '600', color: 'var(--color-burgundy)', fontSize: '0.8rem' }}>{daySchedule.p2.code}</div>
                          <div style={{ fontSize: '0.75rem', color: 'var(--color-text-primary)', marginTop: '0.1rem' }}>{daySchedule.p2.title}</div>
                          <div style={{ fontSize: '0.68rem', color: 'var(--color-text-muted)', marginTop: '0.2rem' }}>
                            {daySchedule.p2.room} &bull; {daySchedule.p2.teacher}
                          </div>
                        </div>
                      )}
                    </td>

                    {/* Morning Break */}
                    <td style={{ background: 'var(--color-canvas-subtle)', textAlign: 'center', color: 'var(--color-text-faint)', fontSize: '0.7rem', fontStyle: 'italic' }}>
                      Break
                    </td>

                    {/* Period 3 */}
                    <td>
                      {daySchedule.p3 && (
                        <div style={{ background: 'var(--color-canvas)', border: '1px solid var(--color-border)', borderRadius: '4px', padding: '0.45rem 0.55rem' }}>
                          <div style={{ fontWeight: '600', color: 'var(--color-burgundy)', fontSize: '0.8rem' }}>{daySchedule.p3.code}</div>
                          <div style={{ fontSize: '0.75rem', color: 'var(--color-text-primary)', marginTop: '0.1rem' }}>{daySchedule.p3.title}</div>
                          <div style={{ fontSize: '0.68rem', color: 'var(--color-text-muted)', marginTop: '0.2rem' }}>
                            {daySchedule.p3.room} &bull; {daySchedule.p3.teacher}
                          </div>
                        </div>
                      )}
                    </td>

                    {/* Period 4 */}
                    <td>
                      {daySchedule.p4 && (
                        <div style={{ background: 'var(--color-canvas)', border: '1px solid var(--color-border)', borderRadius: '4px', padding: '0.45rem 0.55rem' }}>
                          <div style={{ fontWeight: '600', color: 'var(--color-burgundy)', fontSize: '0.8rem' }}>{daySchedule.p4.code}</div>
                          <div style={{ fontSize: '0.75rem', color: 'var(--color-text-primary)', marginTop: '0.1rem' }}>{daySchedule.p4.title}</div>
                          <div style={{ fontSize: '0.68rem', color: 'var(--color-text-muted)', marginTop: '0.2rem' }}>
                            {daySchedule.p4.room} &bull; {daySchedule.p4.teacher}
                          </div>
                        </div>
                      )}
                    </td>

                    {/* Lunch Interval */}
                    <td style={{ background: 'var(--color-canvas-subtle)', textAlign: 'center', color: 'var(--color-text-faint)', fontSize: '0.7rem', fontStyle: 'italic' }}>
                      Lunch
                    </td>

                    {/* Period 5 & 6 (Combined for Labs or separate) */}
                    {daySchedule.p5?.span === 2 ? (
                      <td colSpan={2} style={{ background: 'var(--color-burgundy-subtle)' }}>
                        <div style={{ border: '1px solid var(--color-burgundy-border)', borderRadius: '4px', padding: '0.5rem 0.75rem' }}>
                          <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
                            <span style={{ fontWeight: '600', color: 'var(--color-burgundy)', fontSize: '0.8rem' }}>{daySchedule.p5.code} &bull; 2-Hour Practical Lab</span>
                            <span className="badge badge-burgundy">Lab Block</span>
                          </div>
                          <div style={{ fontSize: '0.75rem', color: 'var(--color-text-primary)', marginTop: '0.1rem', fontWeight: '500' }}>{daySchedule.p5.title}</div>
                          <div style={{ fontSize: '0.68rem', color: 'var(--color-text-muted)', marginTop: '0.2rem' }}>
                            {daySchedule.p5.room} &bull; {daySchedule.p5.teacher}
                          </div>
                        </div>
                      </td>
                    ) : (
                      <>
                        <td>
                          {daySchedule.p5 && (
                            <div style={{ background: 'var(--color-canvas)', border: '1px solid var(--color-border)', borderRadius: '4px', padding: '0.45rem 0.55rem' }}>
                              <div style={{ fontWeight: '600', color: 'var(--color-burgundy)', fontSize: '0.8rem' }}>{daySchedule.p5.code}</div>
                              <div style={{ fontSize: '0.75rem', color: 'var(--color-text-primary)', marginTop: '0.1rem' }}>{daySchedule.p5.title}</div>
                              <div style={{ fontSize: '0.68rem', color: 'var(--color-text-muted)', marginTop: '0.2rem' }}>
                                {daySchedule.p5.room} &bull; {daySchedule.p5.teacher}
                              </div>
                            </div>
                          )}
                        </td>
                        <td>
                          {daySchedule.p6 && (
                            <div style={{ background: 'var(--color-canvas)', border: '1px solid var(--color-border)', borderRadius: '4px', padding: '0.45rem 0.55rem' }}>
                              <div style={{ fontWeight: '600', color: 'var(--color-burgundy)', fontSize: '0.8rem' }}>{daySchedule.p6.code}</div>
                              <div style={{ fontSize: '0.75rem', color: 'var(--color-text-primary)', marginTop: '0.1rem' }}>{daySchedule.p6.title}</div>
                              <div style={{ fontSize: '0.68rem', color: 'var(--color-text-muted)', marginTop: '0.2rem' }}>
                                {daySchedule.p6.room} &bull; {daySchedule.p6.teacher}
                              </div>
                            </div>
                          )}
                        </td>
                      </>
                    )}
                  </tr>
                );
              })}
            </tbody>
          </table>
        </div>
      </div>

      {/* Active Hard & Soft Constraints Audit Table */}
      <div className="editorial-card" style={{ width: '100%', minWidth: 0, boxSizing: 'border-box' }}>
        <div className="editorial-card-header" style={{ flexWrap: 'wrap', gap: '0.5rem' }}>
          <div>
            <div className="editorial-kicker" style={{ marginBottom: '0.25rem' }}>Engine 1 (DAA) Constraint Solver Reference</div>
            <h3 style={{ fontSize: '1.25rem', color: 'var(--color-text-primary)' }}>Institutional Constraint Rule Specifications</h3>
          </div>
          <span className="badge badge-warning">DEMO SPECIFICATIONS</span>
        </div>

        <div className="editorial-table-container" style={{ width: '100%', overflowX: 'auto' }}>
          <table className="editorial-table" style={{ minWidth: '600px' }}>
            <thead>
              <tr>
                <th>Constraint Code</th>
                <th>Classification</th>
                <th>Description</th>
                <th>Solver Heuristic</th>
                <th>Implementation Status</th>
              </tr>
            </thead>
            <tbody>
              <tr>
                <td><code>CONST-HARD-01</code></td>
                <td><span className="badge badge-danger">HARD CONSTRAINT</span></td>
                <td>Teacher cannot be assigned to overlapping periods across multiple classes.</td>
                <td>Minimum Remaining Values (MRV) / Forward Checking</td>
                <td><span className="badge badge-neutral">Phase 8 Solver Pending</span></td>
              </tr>
              <tr>
                <td><code>CONST-HARD-02</code></td>
                <td><span className="badge badge-danger">HARD CONSTRAINT</span></td>
                <td>Classroom capacity must exceed or equal enrolled class strength (CSE-5A = 60).</td>
                <td>Domain Filtering / Capacity Bound Pruning</td>
                <td><span className="badge badge-neutral">Phase 8 Solver Pending</span></td>
              </tr>
              <tr>
                <td><code>CONST-SOFT-01</code></td>
                <td><span className="badge badge-warning">SOFT PREFERENCE</span></td>
                <td>Avoid scheduling heavy laboratory sessions on Monday mornings.</td>
                <td>Penalty Weighting (Cost: 25 pts)</td>
                <td><span className="badge badge-neutral">Phase 8 Solver Pending</span></td>
              </tr>
              <tr>
                <td><code>CONST-TRANS-01</code></td>
                <td><span className="badge badge-brass">CROSS-DOMAIN SYNC</span></td>
                <td>Final class period must conclude at least 15 minutes prior to bus departure.</td>
                <td>Inter-Engine Constraint Propagation</td>
                <td><span className="badge badge-neutral">Phase 8 Solver Pending</span></td>
              </tr>
            </tbody>
          </table>
        </div>
      </div>

      {/* Modal: Propose Constraint Dialog */}
      {showConstraintModal && (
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
          onClick={() => setShowConstraintModal(false)}
        >
          <div
            className="editorial-card"
            style={{ width: '100%', maxWidth: '520px', padding: '2rem', boxSizing: 'border-box' }}
            onClick={(e) => e.stopPropagation()}
          >
            <div className="editorial-card-header">
              <div>
                <div className="editorial-kicker">Engine 2 &bull; Natural Language Proposal</div>
                <h3 style={{ fontSize: '1.35rem', color: 'var(--color-text-primary)' }}>Propose Scheduling Constraint</h3>
              </div>
              <button onClick={() => setShowConstraintModal(false)} className="btn-editorial-subtle">
                &times;
              </button>
            </div>

            {proposalSubmitted ? (
              <div
                style={{
                  background: 'var(--color-success-bg)',
                  border: '1px solid var(--color-success-border)',
                  color: 'var(--color-success)',
                  padding: '1rem',
                  borderRadius: '6px',
                  fontSize: '0.85rem',
                  textAlign: 'center',
                }}
              >
                Constraint proposal simulation recorded. Live validation will activate upon Phase 7 workflow implementation.
              </div>
            ) : (
              <form onSubmit={handleProposeConstraint}>
                <div className="form-group">
                  <label className="form-label" htmlFor="proposalText">
                    Constraint Rule Specification (Natural Language or Structured):
                  </label>
                  <textarea
                    id="proposalText"
                    className="form-textarea"
                    rows={4}
                    placeholder="e.g., Dr. V. Rao is unavailable on Thursday after 2:00 PM due to research committee duties."
                    value={proposalText}
                    onChange={(e) => setProposalText(e.target.value)}
                    required
                  />
                  <p className="editorial-caption" style={{ marginTop: '0.35rem' }}>
                    Engine 2 will parse and convert approved proposals into DAA solver rules in Phase 7.
                  </p>
                </div>

                <div style={{ display: 'flex', justifyContent: 'flex-end', gap: '0.75rem', marginTop: '1.5rem', flexWrap: 'wrap' }}>
                  <button
                    type="button"
                    onClick={() => setShowConstraintModal(false)}
                    className="btn-editorial-secondary"
                  >
                    Cancel
                  </button>
                  <button type="submit" className="btn-editorial-primary">
                    Submit Proposal
                  </button>
                </div>
              </form>
            )}
          </div>
        </div>
      )}
    </div>
  );
}