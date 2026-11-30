import React, { useState } from 'react';
import { useAuth } from '../../context/AuthContext';

export default function TransportationWorkspaceView() {
  const { activeRole } = useAuth();
  const [selectedRouteFilter, setSelectedRouteFilter] = useState('ALL');
  const [showAddRouteModal, setShowAddRouteModal] = useState(false);

  // Enforce approved 6 roles: SUPER_ADMIN, INSTITUTION_ADMIN, TEACHER, STUDENT, TRANSPORT_COORDINATOR, DRIVER
  const canManageFleet = ['SUPER_ADMIN', 'INSTITUTION_ADMIN', 'TRANSPORT_COORDINATOR'].includes(activeRole);
  const isDriver = activeRole === 'DRIVER';

  // Demonstration data for fleet & route verification
  const demoRoutes = [
    {
      code: 'RT-01',
      name: 'North Campus & Majestic Shuttle',
      vehicle: 'KA-04-E-1024',
      vehicleType: 'Volvo 55-Seater',
      driver: 'Ramesh Gowda',
      driverPhone: '+91 98450 12345',
      morningArrival: '08:35 AM',
      eveningDeparture: '04:15 PM',
      stops: ['Hebbal Flyover', 'Mekhri Circle', 'Malleshwaram 8th Cross', 'Navrang Barricade', 'Campus Gate 1'],
      enrolledStudents: 52,
      capacity: 55,
      status: 'Simulated On Schedule',
    },
    {
      code: 'RT-02',
      name: 'South Suburb Express (Jayanagar / JP Nagar)',
      vehicle: 'KA-04-E-2048',
      vehicleType: 'Tata Starbus 50-Seater',
      driver: 'Suresh Kumar',
      driverPhone: '+91 98450 67890',
      morningArrival: '08:40 AM',
      eveningDeparture: '04:15 PM',
      stops: ['Banashankari BDA', 'Jayanagar 4th Block', 'Dairy Circle', 'Koramangala Sony Signal', 'Campus Gate 2'],
      enrolledStudents: 48,
      capacity: 50,
      status: 'Simulated On Schedule',
    },
    {
      code: 'RT-03',
      name: 'East Corridor (Indiranagar / Marathahalli)',
      vehicle: 'KA-04-E-3096',
      vehicleType: 'Ashok Leyland 55-Seater',
      driver: 'Venkatesh Murthy',
      driverPhone: '+91 98450 99887',
      morningArrival: '08:30 AM',
      eveningDeparture: '04:20 PM',
      stops: ['Tin Factory', 'Indiranagar 100ft Road', 'Domlur Bridge', 'Agara Junction', 'Campus Gate 1'],
      enrolledStudents: 55,
      capacity: 55,
      status: 'Simulated At Capacity',
    },
    {
      code: 'RT-04',
      name: 'West Transit Link (Rajajinagar / Vijayanagar)',
      vehicle: 'KA-04-E-4120',
      vehicleType: 'Tata Starbus 45-Seater',
      driver: 'Manjunath Swamy',
      driverPhone: '+91 98450 55443',
      morningArrival: '08:42 AM',
      eveningDeparture: '04:15 PM',
      stops: ['Nagasandra Metro', 'Yeshwanthpur TTMC', 'Rajajinagar 1st Block', 'Campus Gate 2'],
      enrolledStudents: 39,
      capacity: 45,
      status: 'Simulated On Schedule',
    },
  ];

  const filteredRoutes = selectedRouteFilter === 'ALL'
    ? demoRoutes
    : demoRoutes.filter((r) => r.code === selectedRouteFilter);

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
          <strong>Transit Fleet Simulation:</strong> The bus routes, vehicles, driver assignments, and passenger counts below are demonstration records for UI/UX testing. Live MongoDB persistence and dynamic transit dispatch will be activated in Phase 11 (Autonomous Transportation Workspace).
        </div>
      </div>

      {/* Workspace Header */}
      <div className="editorial-card" style={{ width: '100%', minWidth: 0, boxSizing: 'border-box' }}>
        <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'flex-start', flexWrap: 'wrap', gap: '1rem' }}>
          <div style={{ minWidth: 0, flex: 1 }}>
            <div className="editorial-kicker" style={{ marginBottom: '0.25rem' }}>Autonomous Institutional Fleet Management</div>
            <h2 style={{ fontSize: 'clamp(1.35rem, 3.5vw, 1.75rem)', color: 'var(--color-text-primary)' }}>
              Transportation Fleet &amp; Transit Route Schedules
            </h2>
            <p className="editorial-caption" style={{ marginTop: '0.35rem' }}>
              Autonomous transport management synchronizing bus routes, vehicle capacity, and driver shifts with academic departure timetables.
            </p>
          </div>

          <div style={{ display: 'flex', alignItems: 'center', gap: '0.75rem', flexWrap: 'wrap' }}>
            <select
              className="form-select"
              style={{ width: 'auto', minWidth: '150px', padding: '0.45rem 0.75rem', fontSize: '0.825rem' }}
              value={selectedRouteFilter}
              onChange={(e) => setSelectedRouteFilter(e.target.value)}
            >
              <option value="ALL">All Transit Routes (4)</option>
              <option value="RT-01">RT-01 (North Campus)</option>
              <option value="RT-02">RT-02 (South Suburb)</option>
              <option value="RT-03">RT-03 (East Corridor)</option>
              <option value="RT-04">RT-04 (West Transit)</option>
            </select>

            {canManageFleet && (
              <button
                onClick={() => setShowAddRouteModal(true)}
                className="btn-editorial-primary"
                style={{ whiteSpace: 'nowrap' }}
              >
                + Register New Route
              </button>
            )}

            {isDriver && (
              <button
                onClick={() => alert('Driver Trip Log and Passenger Manifest will be activated in Phase 11.')}
                className="btn-editorial-secondary"
                style={{ whiteSpace: 'nowrap' }}
              >
                My Driver Manifest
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
            <span className="editorial-caption">Simulated Fleet</span>
            <div style={{ fontSize: '1.25rem', fontWeight: '600', color: 'var(--color-burgundy)', fontFamily: 'var(--font-serif)', marginTop: '0.15rem' }}>
              12 Buses <span style={{ fontSize: '0.75rem', color: 'var(--color-success)', fontFamily: 'var(--font-sans)', fontWeight: '500' }}>&bull; All Active</span>
            </div>
          </div>

          <div style={{ minWidth: 0 }}>
            <span className="editorial-caption">Operating Routes</span>
            <div style={{ fontSize: '1.25rem', fontWeight: '600', color: 'var(--color-text-primary)', fontFamily: 'var(--font-serif)', marginTop: '0.15rem' }}>
              4 Corridors <span style={{ fontSize: '0.75rem', color: 'var(--color-text-muted)', fontFamily: 'var(--font-sans)', fontWeight: '400' }}>&bull; 19 Stops</span>
            </div>
          </div>

          <div style={{ minWidth: 0 }}>
            <span className="editorial-caption">Simulated Capacity Load</span>
            <div style={{ fontSize: '1.25rem', fontWeight: '600', color: 'var(--color-brass)', fontFamily: 'var(--font-serif)', marginTop: '0.15rem' }}>
              194 / 205 <span style={{ fontSize: '0.75rem', color: 'var(--color-text-muted)', fontFamily: 'var(--font-sans)', fontWeight: '400' }}>(94.6%)</span>
            </div>
          </div>

          <div style={{ minWidth: 0 }}>
            <span className="editorial-caption">Evening Academic Synchronization</span>
            <div style={{ fontSize: '1.25rem', fontWeight: '600', color: 'var(--color-success)', fontFamily: 'var(--font-serif)', marginTop: '0.15rem' }}>
              16:15 PM Departure <span style={{ fontSize: '0.75rem', color: 'var(--color-success)', fontFamily: 'var(--font-sans)', fontWeight: '500' }}>&bull; Locked</span>
            </div>
          </div>
        </div>
      </div>

      {/* Transit Routes Table */}
      <div className="editorial-card" style={{ padding: 0, overflow: 'hidden', width: '100%', minWidth: 0 }}>
        <div style={{ padding: '1.25rem 1.5rem', borderBottom: '1px solid var(--color-border)', display: 'flex', justifyContent: 'space-between', alignItems: 'center', flexWrap: 'wrap', gap: '0.75rem' }}>
          <div>
            <h3 style={{ fontSize: '1.15rem', color: 'var(--color-text-primary)' }}>Institutional Route Directory</h3>
            <span className="editorial-caption">Demonstration stop sequences, allocated buses, and assigned drivers.</span>
          </div>
          <span className="badge badge-warning">SAMPLE DEMO FLEET DATA</span>
        </div>

        <div className="editorial-table-container" style={{ border: 'none', borderRadius: 0, width: '100%', overflowX: 'auto' }}>
          <table className="editorial-table" style={{ minWidth: '750px' }}>
            <thead>
              <tr>
                <th>Route</th>
                <th>Corridor Name</th>
                <th>Assigned Vehicle</th>
                <th>Assigned Driver</th>
                <th>Morning Arrival</th>
                <th>Evening Departure</th>
                <th>Capacity</th>
                <th>Status</th>
              </tr>
            </thead>
            <tbody>
              {filteredRoutes.map((r) => (
                <tr key={r.code}>
                  <td style={{ fontWeight: '600', color: 'var(--color-burgundy)' }}>
                    <code>{r.code}</code>
                  </td>
                  <td>
                    <div style={{ fontWeight: '600', color: 'var(--color-text-primary)' }}>{r.name}</div>
                    <div style={{ fontSize: '0.72rem', color: 'var(--color-text-muted)', marginTop: '0.2rem' }}>
                      Key Stops: {r.stops.join(' &rarr; ')}
                    </div>
                  </td>
                  <td>
                    <div style={{ fontWeight: '500', color: 'var(--color-text-primary)' }}>{r.vehicle}</div>
                    <div style={{ fontSize: '0.7rem', color: 'var(--color-text-muted)' }}>{r.vehicleType}</div>
                  </td>
                  <td>
                    <div style={{ fontWeight: '500', color: 'var(--color-text-primary)' }}>{r.driver}</div>
                    <div style={{ fontSize: '0.7rem', color: 'var(--color-text-muted)' }}>{r.driverPhone}</div>
                  </td>
                  <td>
                    <span className="badge badge-neutral">{r.morningArrival}</span>
                  </td>
                  <td>
                    <span className="badge badge-burgundy">{r.eveningDeparture}</span>
                  </td>
                  <td>
                    <div style={{ fontSize: '0.8rem', fontWeight: '500' }}>
                      {r.enrolledStudents} / {r.capacity}
                    </div>
                    <div style={{ width: '80px', height: '4px', background: 'var(--color-border)', borderRadius: '2px', marginTop: '0.25rem', overflow: 'hidden' }}>
                      <div
                        style={{
                          width: `${(r.enrolledStudents / r.capacity) * 100}%`,
                          height: '100%',
                          background: r.enrolledStudents === r.capacity ? 'var(--color-warning)' : 'var(--color-success)',
                        }}
                      />
                    </div>
                  </td>
                  <td>
                    <span className="badge badge-neutral">
                      {r.status}
                    </span>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      </div>

      {/* Transit Integration with Academic Schedule Invariant */}
      <div className="editorial-card" style={{ background: 'var(--color-surface)', width: '100%', minWidth: 0, boxSizing: 'border-box' }}>
        <div className="editorial-card-header" style={{ flexWrap: 'wrap', gap: '0.5rem' }}>
          <div>
            <div className="editorial-kicker" style={{ marginBottom: '0.25rem' }}>Cross-Engine Architecture Specification</div>
            <h3 style={{ fontSize: '1.2rem', color: 'var(--color-text-primary)' }}>
              Academic &bull; Transit Synchronization Protocol
            </h3>
          </div>
          <span className="badge badge-neutral">SPECIFICATION ACTIVE</span>
        </div>

        <div style={{ display: 'grid', gridTemplateColumns: 'repeat(auto-fit, minmax(260px, 1fr))', gap: '1.25rem', fontSize: '0.825rem' }}>
          <div style={{ padding: '1rem', background: 'var(--color-canvas-subtle)', borderRadius: '6px', border: '1px solid var(--color-border)' }}>
            <strong style={{ color: 'var(--color-burgundy)' }}>1. Departure Fencing Invariant</strong>
            <p style={{ color: 'var(--color-text-secondary)', marginTop: '0.35rem', lineHeight: 1.45 }}>
              All afternoon academic lectures and laboratories conclude at 16:00. Campus bus departures are strictly locked at 16:15, guaranteeing a mandatory 15-minute egress window for commuters.
            </p>
          </div>

          <div style={{ padding: '1rem', background: 'var(--color-canvas-subtle)', borderRadius: '6px', border: '1px solid var(--color-border)' }}>
            <strong style={{ color: 'var(--color-burgundy)' }}>2. Morning Arrival Buffer</strong>
            <p style={{ color: 'var(--color-text-secondary)', marginTop: '0.35rem', lineHeight: 1.45 }}>
              Route arrival target windows are calibrated between 08:30 and 08:45 AM, providing an 15 to 30-minute buffer prior to Period 1 commencement at 09:00 AM.
            </p>
          </div>

          <div style={{ padding: '1rem', background: 'var(--color-canvas-subtle)', borderRadius: '6px', border: '1px solid var(--color-border)' }}>
            <strong style={{ color: 'var(--color-burgundy)' }}>3. Multi-Tenant Data Isolation</strong>
            <p style={{ color: 'var(--color-text-secondary)', marginTop: '0.35rem', lineHeight: 1.45 }}>
              Transport routes, fleet vehicles, and driver records are partitioned by <code>institutionId</code>. Driver licenses and vehicle registrations are verified per institution with zero cross-tenant leakage.
            </p>
          </div>
        </div>
      </div>

      {/* Modal: Add Route Dialog */}
      {showAddRouteModal && (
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
          onClick={() => setShowAddRouteModal(false)}
        >
          <div
            className="editorial-card"
            style={{ width: '100%', maxWidth: '520px', padding: '2rem', boxSizing: 'border-box' }}
            onClick={(e) => e.stopPropagation()}
          >
            <div className="editorial-card-header">
              <div>
                <div className="editorial-kicker">Transport Coordinator Provisioning</div>
                <h3 style={{ fontSize: '1.35rem', color: 'var(--color-text-primary)' }}>Register New Route</h3>
              </div>
              <button onClick={() => setShowAddRouteModal(false)} className="btn-editorial-subtle">
                &times;
              </button>
            </div>

            <div style={{ padding: '1rem', background: 'var(--color-info-bg)', border: '1px solid var(--color-info-border)', borderRadius: '6px', color: 'var(--color-info)', fontSize: '0.825rem', marginBottom: '1.25rem' }}>
              Route registration endpoints will be connected to Phase 11 transport schedule repositories.
            </div>

            <div style={{ display: 'flex', justifyContent: 'flex-end', gap: '0.75rem' }}>
              <button onClick={() => setShowAddRouteModal(false)} className="btn-editorial-secondary">
                Dismiss
              </button>
            </div>
          </div>
        </div>
      )}
    </div>
  );
}