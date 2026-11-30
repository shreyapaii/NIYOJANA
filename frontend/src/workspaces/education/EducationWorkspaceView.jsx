import React, { useState, useEffect } from 'react';
import { useAuth } from '../../context/AuthContext';
import {
  apiGetClasses,
  apiCreateClass,
  apiGetRooms,
  apiCreateRoom,
  apiGetSubjects,
  apiCreateSubject,
  apiGetTeachers,
  apiCreateTeacher,
  apiGetTimeSlots,
  apiGetConstraints,
  apiCreateConstraint,
  apiConfirmConstraint,
  apiGetConstraintAudit,
  apiListTimetables,
  apiGenerateTimetable,
  apiGetJobStatus,
  apiPublishTimetable,
} from '../../api/client';

export default function EducationWorkspaceView() {
  const { accessToken, targetInstitutionId, activeRole, user } = useAuth();

  const [activeTab, setActiveTab] = useState('matrix'); // 'matrix' | 'classes' | 'rooms' | 'subjects' | 'teachers' | 'constraints'
  const [classes, setClasses] = useState([]);
  const [rooms, setRooms] = useState([]);
  const [subjects, setSubjects] = useState([]);
  const [teachers, setTeachers] = useState([]);
  const [timeSlots, setTimeSlots] = useState([]);
  const [constraints, setConstraints] = useState([]);
  const [timetables, setTimetables] = useState([]);
  const [selectedTimetable, setSelectedTimetable] = useState(null);
  const [activeJob, setActiveJob] = useState(null);

  const [isLoading, setIsLoading] = useState(true);
  const [errorMsg, setErrorMsg] = useState(null);
  const [successMsg, setSuccessMsg] = useState(null);

  // Modal / Form states
  const [showClassModal, setShowClassModal] = useState(false);
  const [newClassName, setNewClassName] = useState('');
  const [newClassSemester, setNewClassSemester] = useState(5);
  const [newClassDept, setNewClassDept] = useState('CSE');
  const [newClassCount, setNewClassCount] = useState(40);
  const [newClassYear, setNewClassYear] = useState('2026-2027');

  const [showConstraintModal, setShowConstraintModal] = useState(false);
  const [constraintType, setConstraintType] = useState('TEACHER_UNAVAILABLE');
  const [constraintTargetType, setConstraintTargetType] = useState('TEACHER');
  const [constraintTargetId, setConstraintTargetId] = useState('');
  const [constraintNL, setConstraintNL] = useState('');

  const [auditLogs, setAuditLogs] = useState([]);
  const [showAuditModal, setShowAuditModal] = useState(false);

  const canMutate = ['SUPER_ADMIN', 'INSTITUTION_ADMIN'].includes(activeRole);
  const canProposeConstraint = ['SUPER_ADMIN', 'INSTITUTION_ADMIN', 'TEACHER'].includes(activeRole);

  const loadData = async () => {
    setIsLoading(true);
    setErrorMsg(null);
    try {
      const [clsList, roomList, subList, tList, slotList, cList, ttList] = await Promise.all([
        apiGetClasses(accessToken, targetInstitutionId).catch(() => []),
        apiGetRooms(accessToken, targetInstitutionId).catch(() => []),
        apiGetSubjects(accessToken, targetInstitutionId).catch(() => []),
        apiGetTeachers(accessToken, targetInstitutionId).catch(() => []),
        apiGetTimeSlots(accessToken, targetInstitutionId).catch(() => []),
        apiGetConstraints(accessToken, targetInstitutionId).catch(() => []),
        apiListTimetables({}, accessToken, targetInstitutionId).catch(() => []),
      ]);

      setClasses(Array.isArray(clsList) ? clsList : []);
      setRooms(Array.isArray(roomList) ? roomList : []);
      setSubjects(Array.isArray(subList) ? subList : []);
      setTeachers(Array.isArray(tList) ? tList : []);
      setTimeSlots(Array.isArray(slotList) ? slotList : []);
      setConstraints(Array.isArray(cList) ? cList : []);
      setTimetables(Array.isArray(ttList) ? ttList : []);

      if (Array.isArray(ttList) && ttList.length > 0) {
        setSelectedTimetable(ttList[0]);
      }
    } catch (err) {
      setErrorMsg(err.message || 'Failed to load education resources');
    } finally {
      setIsLoading(false);
    }
  };

  useEffect(() => {
    loadData();
  }, [accessToken, targetInstitutionId]);

  const handleCreateClass = async (e) => {
    e.preventDefault();
    try {
      await apiCreateClass({
        name: newClassName,
        semester: Number(newClassSemester),
        department: newClassDept,
        studentCount: Number(newClassCount),
        academicYear: newClassYear,
      }, accessToken, targetInstitutionId);

      setSuccessMsg(`Class ${newClassName} successfully created.`);
      setShowClassModal(false);
      setNewClassName('');
      loadData();
    } catch (err) {
      setErrorMsg(err.message);
    }
  };

  const handleProposeConstraint = async (e) => {
    e.preventDefault();
    try {
      await apiCreateConstraint({
        type: constraintType,
        targetEntity: constraintTargetType,
        targetId: constraintTargetId,
        mandatory: true,
        naturalLanguageSource: constraintNL,
        parameters: { notes: constraintNL },
      }, accessToken, targetInstitutionId);

      setSuccessMsg('Constraint proposed successfully.');
      setShowConstraintModal(false);
      setConstraintNL('');
      loadData();
    } catch (err) {
      setErrorMsg(err.message);
    }
  };

  const handleConfirmConstraint = async (id) => {
    try {
      await apiConfirmConstraint(id, accessToken, targetInstitutionId);
      setSuccessMsg('Constraint confirmed by institutional authority.');
      loadData();
    } catch (err) {
      setErrorMsg(err.message);
    }
  };

  const handleViewAudit = async (id) => {
    try {
      const logs = await apiGetConstraintAudit(id, accessToken, targetInstitutionId);
      setAuditLogs(logs || []);
      setShowAuditModal(true);
    } catch (err) {
      setErrorMsg(err.message);
    }
  };

  const handleTriggerSolver = async () => {
    setErrorMsg(null);
    setSuccessMsg('Dispatching CSP Timetable Generation Job to Operating System Execution Engine...');
    try {
      const job = await apiGenerateTimetable({
        academicYear: '2026-2027',
        semester: 5,
        department: 'CSE',
        maxSearchDurationSeconds: 30,
      }, accessToken, targetInstitutionId);

      setActiveJob(job);
      setSuccessMsg(`Job #${job.id} dispatched in state ${job.status}. Polling execution...`);

      // Poll for job completion
      const intervalId = setInterval(async () => {
        try {
          const updatedJob = await apiGetJobStatus(job.id, accessToken, targetInstitutionId);
          setActiveJob(updatedJob);
          if (updatedJob.status === 'COMPLETED' || updatedJob.status === 'FAILED_VALIDATION' || updatedJob.status === 'TIMED_OUT') {
            clearInterval(intervalId);
            if (updatedJob.status === 'COMPLETED') {
              setSuccessMsg(`Scheduling Job #${updatedJob.id} completed successfully in ${updatedJob.executionDurationMs}ms.`);
              loadData();
            } else {
              setErrorMsg(`Job #${updatedJob.id} failed: ${updatedJob.diagnostics?.summary || updatedJob.status}`);
            }
          }
        } catch {
          clearInterval(intervalId);
        }
      }, 1500);
    } catch (err) {
      setErrorMsg(err.message);
    }
  };

  const handlePublishTimetable = async (ttId) => {
    try {
      const published = await apiPublishTimetable(ttId, accessToken, targetInstitutionId);
      setSuccessMsg(`Timetable ${published.id} published successfully!`);
      loadData();
    } catch (err) {
      setErrorMsg(err.message);
    }
  };

  const days = ['MONDAY', 'TUESDAY', 'WEDNESDAY', 'THURSDAY', 'FRIDAY'];

  return (
    <div style={{ padding: '1.5rem', maxWidth: '1400px', margin: '0 auto' }}>
      {/* Header Banner */}
      <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '1.5rem', flexWrap: 'wrap', gap: '1rem' }}>
        <div>
          <h1 style={{ fontFamily: 'var(--font-serif)', fontSize: '2rem', color: 'var(--color-burgundy)', margin: 0 }}>
            Education Workspace
          </h1>
          <p style={{ color: 'var(--color-text-muted)', fontSize: '0.95rem', marginTop: '0.25rem' }}>
            Academic Scheduling, Resource Allocation & Independent Validation Engine
          </p>
        </div>

        {canMutate && (
          <div style={{ display: 'flex', gap: '0.75rem' }}>
            <button
              onClick={handleTriggerSolver}
              className="btn btn-primary"
              style={{
                backgroundColor: 'var(--color-burgundy)',
                color: '#fff',
                padding: '0.6rem 1.25rem',
                borderRadius: '6px',
                fontWeight: 600,
                border: 'none',
                cursor: 'pointer',
              }}
            >
              ⚡ Run CSP Solver
            </button>
            <button
              onClick={() => setShowClassModal(true)}
              className="btn btn-secondary"
              style={{
                backgroundColor: 'var(--color-canvas-subtle)',
                color: 'var(--color-text-primary)',
                padding: '0.6rem 1.25rem',
                borderRadius: '6px',
                border: '1px solid var(--color-border)',
                fontWeight: 600,
                cursor: 'pointer',
              }}
            >
              + Add Class
            </button>
          </div>
        )}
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

      {/* Tabs */}
      <div style={{ display: 'flex', borderBottom: '1px solid var(--color-border)', marginBottom: '1.5rem', gap: '0.5rem' }}>
        {[
          { key: 'matrix', label: 'Timetable Matrix' },
          { key: 'classes', label: `Classes (${classes.length})` },
          { key: 'rooms', label: `Classrooms (${rooms.length})` },
          { key: 'subjects', label: `Subjects (${subjects.length})` },
          { key: 'teachers', label: `Faculty (${teachers.length})` },
          { key: 'constraints', label: `Constraints (${constraints.length})` },
        ].map((t) => (
          <button
            key={t.key}
            onClick={() => setActiveTab(t.key)}
            style={{
              padding: '0.6rem 1rem',
              border: 'none',
              borderBottom: activeTab === t.key ? '2px solid var(--color-burgundy)' : '2px solid transparent',
              background: 'none',
              fontWeight: activeTab === t.key ? 600 : 400,
              color: activeTab === t.key ? 'var(--color-burgundy)' : 'var(--color-text-secondary)',
              cursor: 'pointer',
            }}
          >
            {t.label}
          </button>
        ))}
      </div>

      {/* Tab Content 1: Timetable Matrix */}
      {activeTab === 'matrix' && (
        <div>
          <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '1rem', flexWrap: 'wrap', gap: '1rem' }}>
            <div style={{ display: 'flex', alignItems: 'center', gap: '1rem' }}>
              <span style={{ fontWeight: 600, color: 'var(--color-text-primary)' }}>Select Timetable:</span>
              <select
                value={selectedTimetable?.id || ''}
                onChange={(e) => setSelectedTimetable(timetables.find((t) => t.id === e.target.value) || null)}
                style={{ padding: '0.4rem 0.8rem', borderRadius: '4px', border: '1px solid var(--color-border)' }}
              >
                {timetables.map((t) => (
                  <option key={t.id} value={t.id}>
                    {t.academicYear} - {t.department} Sem {t.semester} ({t.status}) [{t.id.slice(-6)}]
                  </option>
                ))}
              </select>
            </div>

            {selectedTimetable && (
              <div style={{ display: 'flex', alignItems: 'center', gap: '1rem' }}>
                <span
                  style={{
                    padding: '0.25rem 0.6rem',
                    borderRadius: '4px',
                    fontSize: '0.85rem',
                    fontWeight: 600,
                    backgroundColor: selectedTimetable.status === 'PUBLISHED' ? 'var(--color-success-bg)' : 'var(--color-warning-bg)',
                    color: selectedTimetable.status === 'PUBLISHED' ? 'var(--color-success)' : 'var(--color-warning)',
                  }}
                >
                  Status: {selectedTimetable.status}
                </span>

                {selectedTimetable.validationReport && (
                  <span
                    style={{
                      padding: '0.25rem 0.6rem',
                      borderRadius: '4px',
                      fontSize: '0.85rem',
                      fontWeight: 600,
                      backgroundColor: selectedTimetable.validationReport.passed ? 'var(--color-success-bg)' : 'var(--color-danger-bg)',
                      color: selectedTimetable.validationReport.passed ? 'var(--color-success)' : 'var(--color-danger)',
                    }}
                  >
                    Audit: {selectedTimetable.validationReport.passed ? 'Passed (0 Conflicts)' : `${selectedTimetable.validationReport.totalViolationsCount} Violations`}
                  </span>
                )}

                {canMutate && selectedTimetable.status === 'DRAFT' && (
                  <button
                    onClick={() => handlePublishTimetable(selectedTimetable.id)}
                    disabled={!selectedTimetable.validationReport?.passed}
                    style={{
                      padding: '0.4rem 0.8rem',
                      borderRadius: '4px',
                      backgroundColor: selectedTimetable.validationReport?.passed ? 'var(--color-success)' : 'var(--color-border)',
                      color: '#fff',
                      border: 'none',
                      cursor: selectedTimetable.validationReport?.passed ? 'pointer' : 'not-allowed',
                      fontWeight: 600,
                    }}
                  >
                    Publish Schedule
                  </button>
                )}
              </div>
            )}
          </div>

          {/* Timetable Matrix Grid */}
          {selectedTimetable && selectedTimetable.entries && selectedTimetable.entries.length > 0 ? (
            <div style={{ overflowX: 'auto', border: '1px solid var(--color-border)', borderRadius: '8px', backgroundColor: 'var(--color-surface)' }}>
              <table style={{ width: '100%', borderCollapse: 'collapse', textAlign: 'left', fontSize: '0.875rem' }}>
                <thead>
                  <tr style={{ backgroundColor: 'var(--color-canvas-subtle)', borderBottom: '1px solid var(--color-border)' }}>
                    <th style={{ padding: '0.75rem 1rem', width: '120px' }}>Day</th>
                    {[1, 2, 3, 4, 5, 6].map((p) => (
                      <th key={p} style={{ padding: '0.75rem 1rem' }}>Period {p}</th>
                    ))}
                  </tr>
                </thead>
                <tbody>
                  {days.map((day) => {
                    const daySlots = timeSlots.filter((s) => s.dayOfWeek === day && !s.isBreak);
                    return (
                      <tr key={day} style={{ borderBottom: '1px solid var(--color-border-subtle)' }}>
                        <td style={{ padding: '0.75rem 1rem', fontWeight: 600, backgroundColor: 'var(--color-canvas-subtle)' }}>
                          {day}
                        </td>
                        {[1, 2, 3, 4, 5, 6].map((periodIndex) => {
                          const slot = daySlots.find((s) => s.periodIndex === periodIndex);
                          const entry = slot ? selectedTimetable.entries.find((e) => e.timeSlotId === slot.id) : null;
                          const subject = entry ? subjects.find((s) => s.id === entry.subjectId) : null;
                          const teacher = entry ? teachers.find((t) => t.id === entry.teacherId) : null;
                          const room = entry ? rooms.find((r) => r.id === entry.classroomId) : null;

                          return (
                            <td key={periodIndex} style={{ padding: '0.75rem 1rem', verticalAlign: 'top', minWidth: '160px' }}>
                              {entry ? (
                                <div style={{ padding: '0.5rem', backgroundColor: 'var(--color-burgundy-subtle)', borderRadius: '6px', border: '1px solid var(--color-burgundy-border)' }}>
                                  <div style={{ fontWeight: 600, color: 'var(--color-burgundy)' }}>
                                    {subject?.code || entry.subjectId} - {subject?.name || ''}
                                  </div>
                                  <div style={{ fontSize: '0.75rem', color: 'var(--color-text-secondary)', marginTop: '0.2rem' }}>
                                    Room: {room?.roomNumber || entry.classroomId}
                                  </div>
                                  <div style={{ fontSize: '0.75rem', color: 'var(--color-text-muted)' }}>
                                    {teacher?.fullName || entry.teacherId}
                                  </div>
                                </div>
                              ) : (
                                <span style={{ color: 'var(--color-text-faint)', fontStyle: 'italic' }}>Open Slot</span>
                              )}
                            </td>
                          );
                        })}
                      </tr>
                    );
                  })}
                </tbody>
              </table>
            </div>
          ) : (
            <div style={{ padding: '3rem', textAlign: 'center', backgroundColor: 'var(--color-canvas-subtle)', borderRadius: '8px' }}>
              <p style={{ color: 'var(--color-text-muted)', fontSize: '1.1rem' }}>No timetable entries available for the selected scope.</p>
              {canMutate && (
                <button
                  onClick={handleTriggerSolver}
                  style={{
                    marginTop: '1rem',
                    padding: '0.6rem 1.25rem',
                    backgroundColor: 'var(--color-burgundy)',
                    color: '#fff',
                    borderRadius: '6px',
                    border: 'none',
                    fontWeight: 600,
                    cursor: 'pointer',
                  }}
                >
                  ⚡ Run CSP Solver to Generate Schedule
                </button>
              )}
            </div>
          )}
        </div>
      )}

      {/* Tab Content 2: Classes */}
      {activeTab === 'classes' && (
        <div style={{ backgroundColor: 'var(--color-surface)', borderRadius: '8px', border: '1px solid var(--color-border)', overflow: 'hidden' }}>
          <table style={{ width: '100%', borderCollapse: 'collapse', fontSize: '0.9rem' }}>
            <thead>
              <tr style={{ backgroundColor: 'var(--color-canvas-subtle)', borderBottom: '1px solid var(--color-border)' }}>
                <th style={{ padding: '0.75rem 1rem' }}>Name</th>
                <th style={{ padding: '0.75rem 1rem' }}>Department</th>
                <th style={{ padding: '0.75rem 1rem' }}>Semester</th>
                <th style={{ padding: '0.75rem 1rem' }}>Students</th>
                <th style={{ padding: '0.75rem 1rem' }}>Academic Year</th>
                <th style={{ padding: '0.75rem 1rem' }}>Status</th>
              </tr>
            </thead>
            <tbody>
              {classes.map((c) => (
                <tr key={c.id} style={{ borderBottom: '1px solid var(--color-border-subtle)' }}>
                  <td style={{ padding: '0.75rem 1rem', fontWeight: 600 }}>{c.name}</td>
                  <td style={{ padding: '0.75rem 1rem' }}>{c.department}</td>
                  <td style={{ padding: '0.75rem 1rem' }}>Sem {c.semester}</td>
                  <td style={{ padding: '0.75rem 1rem' }}>{c.studentCount}</td>
                  <td style={{ padding: '0.75rem 1rem' }}>{c.academicYear}</td>
                  <td style={{ padding: '0.75rem 1rem' }}>
                    <span style={{ color: c.active ? 'var(--color-success)' : 'var(--color-danger)' }}>
                      {c.active ? 'Active' : 'Inactive'}
                    </span>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}

      {/* Tab Content 3: Classrooms */}
      {activeTab === 'rooms' && (
        <div style={{ backgroundColor: 'var(--color-surface)', borderRadius: '8px', border: '1px solid var(--color-border)', overflow: 'hidden' }}>
          <table style={{ width: '100%', borderCollapse: 'collapse', fontSize: '0.9rem' }}>
            <thead>
              <tr style={{ backgroundColor: 'var(--color-canvas-subtle)', borderBottom: '1px solid var(--color-border)' }}>
                <th style={{ padding: '0.75rem 1rem' }}>Room #</th>
                <th style={{ padding: '0.75rem 1rem' }}>Building</th>
                <th style={{ padding: '0.75rem 1rem' }}>Capacity</th>
                <th style={{ padding: '0.75rem 1rem' }}>Room Type</th>
                <th style={{ padding: '0.75rem 1rem' }}>Status</th>
              </tr>
            </thead>
            <tbody>
              {rooms.map((r) => (
                <tr key={r.id} style={{ borderBottom: '1px solid var(--color-border-subtle)' }}>
                  <td style={{ padding: '0.75rem 1rem', fontWeight: 600 }}>{r.roomNumber}</td>
                  <td style={{ padding: '0.75rem 1rem' }}>{r.building}</td>
                  <td style={{ padding: '0.75rem 1rem' }}>{r.capacity} seats</td>
                  <td style={{ padding: '0.75rem 1rem' }}>{r.roomType}</td>
                  <td style={{ padding: '0.75rem 1rem' }}>
                    <span style={{ color: r.active ? 'var(--color-success)' : 'var(--color-danger)' }}>
                      {r.active ? 'Active' : 'Inactive'}
                    </span>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}

      {/* Tab Content 4: Subjects */}
      {activeTab === 'subjects' && (
        <div style={{ backgroundColor: 'var(--color-surface)', borderRadius: '8px', border: '1px solid var(--color-border)', overflow: 'hidden' }}>
          <table style={{ width: '100%', borderCollapse: 'collapse', fontSize: '0.9rem' }}>
            <thead>
              <tr style={{ backgroundColor: 'var(--color-canvas-subtle)', borderBottom: '1px solid var(--color-border)' }}>
                <th style={{ padding: '0.75rem 1rem' }}>Code</th>
                <th style={{ padding: '0.75rem 1rem' }}>Title</th>
                <th style={{ padding: '0.75rem 1rem' }}>Credits</th>
                <th style={{ padding: '0.75rem 1rem' }}>Weekly Periods</th>
                <th style={{ padding: '0.75rem 1rem' }}>Type</th>
              </tr>
            </thead>
            <tbody>
              {subjects.map((s) => (
                <tr key={s.id} style={{ borderBottom: '1px solid var(--color-border-subtle)' }}>
                  <td style={{ padding: '0.75rem 1rem', fontWeight: 600 }}>{s.code}</td>
                  <td style={{ padding: '0.75rem 1rem' }}>{s.name}</td>
                  <td style={{ padding: '0.75rem 1rem' }}>{s.credits}</td>
                  <td style={{ padding: '0.75rem 1rem' }}>{s.weeklyPeriods} hrs/wk</td>
                  <td style={{ padding: '0.75rem 1rem' }}>{s.type}</td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}

      {/* Tab Content 5: Teachers */}
      {activeTab === 'teachers' && (
        <div style={{ backgroundColor: 'var(--color-surface)', borderRadius: '8px', border: '1px solid var(--color-border)', overflow: 'hidden' }}>
          <table style={{ width: '100%', borderCollapse: 'collapse', fontSize: '0.9rem' }}>
            <thead>
              <tr style={{ backgroundColor: 'var(--color-canvas-subtle)', borderBottom: '1px solid var(--color-border)' }}>
                <th style={{ padding: '0.75rem 1rem' }}>Emp Code</th>
                <th style={{ padding: '0.75rem 1rem' }}>Full Name</th>
                <th style={{ padding: '0.75rem 1rem' }}>Department</th>
                <th style={{ padding: '0.75rem 1rem' }}>Email</th>
                <th style={{ padding: '0.75rem 1rem' }}>Max Daily Hours</th>
                <th style={{ padding: '0.75rem 1rem' }}>Max Weekly Hours</th>
              </tr>
            </thead>
            <tbody>
              {teachers.map((t) => (
                <tr key={t.id} style={{ borderBottom: '1px solid var(--color-border-subtle)' }}>
                  <td style={{ padding: '0.75rem 1rem', fontWeight: 600 }}>{t.employeeCode}</td>
                  <td style={{ padding: '0.75rem 1rem' }}>{t.fullName}</td>
                  <td style={{ padding: '0.75rem 1rem' }}>{t.department}</td>
                  <td style={{ padding: '0.75rem 1rem' }}>{t.email}</td>
                  <td style={{ padding: '0.75rem 1rem' }}>{t.maxDailyHours} hrs</td>
                  <td style={{ padding: '0.75rem 1rem' }}>{t.maxWeeklyHours} hrs</td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}

      {/* Tab Content 6: Constraints & Human-in-the-Loop */}
      {activeTab === 'constraints' && (
        <div>
          <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '1rem' }}>
            <p style={{ color: 'var(--color-text-muted)' }}>
              Confirmed constraints are frozen into immutable snapshots during CSP execution.
            </p>
            {canProposeConstraint && (
              <button
                onClick={() => setShowConstraintModal(true)}
                style={{
                  padding: '0.5rem 1rem',
                  backgroundColor: 'var(--color-brass)',
                  color: '#fff',
                  borderRadius: '4px',
                  border: 'none',
                  fontWeight: 600,
                  cursor: 'pointer',
                }}
              >
                + Propose Constraint
              </button>
            )}
          </div>

          <div style={{ backgroundColor: 'var(--color-surface)', borderRadius: '8px', border: '1px solid var(--color-border)', overflow: 'hidden' }}>
            <table style={{ width: '100%', borderCollapse: 'collapse', fontSize: '0.9rem' }}>
              <thead>
                <tr style={{ backgroundColor: 'var(--color-canvas-subtle)', borderBottom: '1px solid var(--color-border)' }}>
                  <th style={{ padding: '0.75rem 1rem' }}>Type</th>
                  <th style={{ padding: '0.75rem 1rem' }}>Target</th>
                  <th style={{ padding: '0.75rem 1rem' }}>Natural Language Description</th>
                  <th style={{ padding: '0.75rem 1rem' }}>Version</th>
                  <th style={{ padding: '0.75rem 1rem' }}>Status</th>
                  <th style={{ padding: '0.75rem 1rem' }}>Actions</th>
                </tr>
              </thead>
              <tbody>
                {constraints.map((c) => (
                  <tr key={c.id} style={{ borderBottom: '1px solid var(--color-border-subtle)' }}>
                    <td style={{ padding: '0.75rem 1rem', fontWeight: 600 }}>{c.type}</td>
                    <td style={{ padding: '0.75rem 1rem' }}>{c.targetEntity} ({c.targetId})</td>
                    <td style={{ padding: '0.75rem 1rem' }}>{c.naturalLanguageSource || JSON.stringify(c.parameters)}</td>
                    <td style={{ padding: '0.75rem 1rem' }}>v{c.version}</td>
                    <td style={{ padding: '0.75rem 1rem' }}>
                      <span
                        style={{
                          padding: '0.2rem 0.5rem',
                          borderRadius: '4px',
                          fontSize: '0.8rem',
                          fontWeight: 600,
                          backgroundColor: c.status === 'CONFIRMED' ? 'var(--color-success-bg)' : 'var(--color-warning-bg)',
                          color: c.status === 'CONFIRMED' ? 'var(--color-success)' : 'var(--color-warning)',
                        }}
                      >
                        {c.status}
                      </span>
                    </td>
                    <td style={{ padding: '0.75rem 1rem' }}>
                      <div style={{ display: 'flex', gap: '0.5rem' }}>
                        {canMutate && c.status === 'PROPOSED' && (
                          <button
                            onClick={() => handleConfirmConstraint(c.id)}
                            style={{
                              padding: '0.25rem 0.5rem',
                              backgroundColor: 'var(--color-success)',
                              color: '#fff',
                              borderRadius: '4px',
                              border: 'none',
                              fontSize: '0.8rem',
                              cursor: 'pointer',
                            }}
                          >
                            Confirm
                          </button>
                        )}
                        <button
                          onClick={() => handleViewAudit(c.id)}
                          style={{
                            padding: '0.25rem 0.5rem',
                            backgroundColor: 'var(--color-canvas-subtle)',
                            color: 'var(--color-text-secondary)',
                            borderRadius: '4px',
                            border: '1px solid var(--color-border)',
                            fontSize: '0.8rem',
                            cursor: 'pointer',
                          }}
                        >
                          Audit
                        </button>
                      </div>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </div>
      )}

      {/* Modal: Add Class */}
      {showClassModal && (
        <div style={{ position: 'fixed', inset: 0, backgroundColor: 'rgba(0,0,0,0.5)', display: 'flex', alignItems: 'center', justifyContent: 'center', zIndex: 100 }}>
          <div style={{ backgroundColor: 'var(--color-surface)', padding: '2rem', borderRadius: '8px', width: '420px', maxWidth: '90%' }}>
            <h3 style={{ margin: '0 0 1rem 0', fontFamily: 'var(--font-serif)', color: 'var(--color-burgundy)' }}>Create Academic Cohort</h3>
            <form onSubmit={handleCreateClass}>
              <div style={{ marginBottom: '1rem' }}>
                <label style={{ display: 'block', fontSize: '0.85rem', marginBottom: '0.25rem' }}>Cohort Name (e.g., CSE-5A)</label>
                <input
                  type="text"
                  required
                  value={newClassName}
                  onChange={(e) => setNewClassName(e.target.value)}
                  style={{ width: '100%', padding: '0.5rem', borderRadius: '4px', border: '1px solid var(--color-border)' }}
                />
              </div>
              <div style={{ marginBottom: '1rem' }}>
                <label style={{ display: 'block', fontSize: '0.85rem', marginBottom: '0.25rem' }}>Semester (1 - 10)</label>
                <input
                  type="number"
                  min="1"
                  max="10"
                  required
                  value={newClassSemester}
                  onChange={(e) => setNewClassSemester(e.target.value)}
                  style={{ width: '100%', padding: '0.5rem', borderRadius: '4px', border: '1px solid var(--color-border)' }}
                />
              </div>
              <div style={{ marginBottom: '1rem' }}>
                <label style={{ display: 'block', fontSize: '0.85rem', marginBottom: '0.25rem' }}>Department</label>
                <input
                  type="text"
                  required
                  value={newClassDept}
                  onChange={(e) => setNewClassDept(e.target.value)}
                  style={{ width: '100%', padding: '0.5rem', borderRadius: '4px', border: '1px solid var(--color-border)' }}
                />
              </div>
              <div style={{ marginBottom: '1rem' }}>
                <label style={{ display: 'block', fontSize: '0.85rem', marginBottom: '0.25rem' }}>Student Count</label>
                <input
                  type="number"
                  min="1"
                  required
                  value={newClassCount}
                  onChange={(e) => setNewClassCount(e.target.value)}
                  style={{ width: '100%', padding: '0.5rem', borderRadius: '4px', border: '1px solid var(--color-border)' }}
                />
              </div>
              <div style={{ display: 'flex', justifyContent: 'flex-end', gap: '0.5rem', marginTop: '1.5rem' }}>
                <button
                  type="button"
                  onClick={() => setShowClassModal(false)}
                  style={{ padding: '0.5rem 1rem', background: 'none', border: '1px solid var(--color-border)', borderRadius: '4px', cursor: 'pointer' }}
                >
                  Cancel
                </button>
                <button
                  type="submit"
                  style={{ padding: '0.5rem 1rem', backgroundColor: 'var(--color-burgundy)', color: '#fff', border: 'none', borderRadius: '4px', fontWeight: 600, cursor: 'pointer' }}
                >
                  Save Cohort
                </button>
              </div>
            </form>
          </div>
        </div>
      )}

      {/* Modal: Propose Constraint */}
      {showConstraintModal && (
        <div style={{ position: 'fixed', inset: 0, backgroundColor: 'rgba(0,0,0,0.5)', display: 'flex', alignItems: 'center', justifyContent: 'center', zIndex: 100 }}>
          <div style={{ backgroundColor: 'var(--color-surface)', padding: '2rem', borderRadius: '8px', width: '480px', maxWidth: '90%' }}>
            <h3 style={{ margin: '0 0 1rem 0', fontFamily: 'var(--font-serif)', color: 'var(--color-burgundy)' }}>Propose Scheduling Rule</h3>
            <form onSubmit={handleProposeConstraint}>
              <div style={{ marginBottom: '1rem' }}>
                <label style={{ display: 'block', fontSize: '0.85rem', marginBottom: '0.25rem' }}>Constraint Rule Type</label>
                <select
                  value={constraintType}
                  onChange={(e) => setConstraintType(e.target.value)}
                  style={{ width: '100%', padding: '0.5rem', borderRadius: '4px', border: '1px solid var(--color-border)' }}
                >
                  <option value="TEACHER_UNAVAILABLE">TEACHER_UNAVAILABLE</option>
                  <option value="ROOM_UNAVAILABLE">ROOM_UNAVAILABLE</option>
                  <option value="ROOM_CAPACITY">ROOM_CAPACITY</option>
                  <option value="MAX_DAILY_HOURS">MAX_DAILY_HOURS</option>
                  <option value="CONSECUTIVE_SLOTS">CONSECUTIVE_SLOTS</option>
                </select>
              </div>
              <div style={{ marginBottom: '1rem' }}>
                <label style={{ display: 'block', fontSize: '0.85rem', marginBottom: '0.25rem' }}>Target Entity Type</label>
                <select
                  value={constraintTargetType}
                  onChange={(e) => setConstraintTargetType(e.target.value)}
                  style={{ width: '100%', padding: '0.5rem', borderRadius: '4px', border: '1px solid var(--color-border)' }}
                >
                  <option value="TEACHER">TEACHER</option>
                  <option value="CLASSROOM">CLASSROOM</option>
                  <option value="ACADEMIC_CLASS">ACADEMIC_CLASS</option>
                  <option value="SUBJECT">SUBJECT</option>
                </select>
              </div>
              <div style={{ marginBottom: '1rem' }}>
                <label style={{ display: 'block', fontSize: '0.85rem', marginBottom: '0.25rem' }}>Target Entity ID</label>
                <input
                  type="text"
                  required
                  placeholder="e.g. t-1 or teacher ID"
                  value={constraintTargetId}
                  onChange={(e) => setConstraintTargetId(e.target.value)}
                  style={{ width: '100%', padding: '0.5rem', borderRadius: '4px', border: '1px solid var(--color-border)' }}
                />
              </div>
              <div style={{ marginBottom: '1rem' }}>
                <label style={{ display: 'block', fontSize: '0.85rem', marginBottom: '0.25rem' }}>Natural Language Description</label>
                <textarea
                  rows="3"
                  placeholder="e.g. Dr. Rao unavailable on Monday Period 1 due to department research meeting"
                  value={constraintNL}
                  onChange={(e) => setConstraintNL(e.target.value)}
                  style={{ width: '100%', padding: '0.5rem', borderRadius: '4px', border: '1px solid var(--color-border)' }}
                />
              </div>
              <div style={{ display: 'flex', justifyContent: 'flex-end', gap: '0.5rem', marginTop: '1.5rem' }}>
                <button
                  type="button"
                  onClick={() => setShowConstraintModal(false)}
                  style={{ padding: '0.5rem 1rem', background: 'none', border: '1px solid var(--color-border)', borderRadius: '4px', cursor: 'pointer' }}
                >
                  Cancel
                </button>
                <button
                  type="submit"
                  style={{ padding: '0.5rem 1rem', backgroundColor: 'var(--color-brass)', color: '#fff', border: 'none', borderRadius: '4px', fontWeight: 600, cursor: 'pointer' }}
                >
                  Propose Rule
                </button>
              </div>
            </form>
          </div>
        </div>
      )}

      {/* Modal: Audit Logs */}
      {showAuditModal && (
        <div style={{ position: 'fixed', inset: 0, backgroundColor: 'rgba(0,0,0,0.5)', display: 'flex', alignItems: 'center', justifyContent: 'center', zIndex: 100 }}>
          <div style={{ backgroundColor: 'var(--color-surface)', padding: '2rem', borderRadius: '8px', width: '560px', maxWidth: '90%', maxHeight: '80vh', overflowY: 'auto' }}>
            <h3 style={{ margin: '0 0 1rem 0', fontFamily: 'var(--font-serif)', color: 'var(--color-burgundy)' }}>Constraint Audit Trail</h3>
            {auditLogs.length === 0 ? (
              <p style={{ color: 'var(--color-text-muted)' }}>No audit entries recorded for this constraint.</p>
            ) : (
              <div style={{ display: 'flex', flexDirection: 'column', gap: '0.75rem' }}>
                {auditLogs.map((log) => (
                  <div key={log.id} style={{ padding: '0.75rem', backgroundColor: 'var(--color-canvas-subtle)', borderRadius: '6px', border: '1px solid var(--color-border)' }}>
                    <div style={{ display: 'flex', justifyContent: 'space-between', fontWeight: 600, fontSize: '0.85rem' }}>
                      <span>Action: {log.action}</span>
                      <span>v{log.versionBefore} → v{log.versionAfter}</span>
                    </div>
                    <div style={{ fontSize: '0.8rem', color: 'var(--color-text-secondary)', marginTop: '0.25rem' }}>
                      Admin: {log.performedByAdminId}
                    </div>
                    <div style={{ fontSize: '0.8rem', color: 'var(--color-text-muted)', marginTop: '0.2rem' }}>
                      Reason: {log.reason}
                    </div>
                  </div>
                ))}
              </div>
            )}
            <div style={{ display: 'flex', justifyContent: 'flex-end', marginTop: '1.5rem' }}>
              <button
                onClick={() => setShowAuditModal(false)}
                style={{ padding: '0.5rem 1rem', backgroundColor: 'var(--color-burgundy)', color: '#fff', border: 'none', borderRadius: '4px', fontWeight: 600, cursor: 'pointer' }}
              >
                Close
              </button>
            </div>
          </div>
        </div>
      )}
    </div>
  );
}
