import React, { useState, useEffect } from 'react';
import { useAuth } from '../../context/AuthContext';
import {
  apiGetRoutes,
  apiCreateRoute,
  apiGetVehicles,
  apiCreateVehicle,
  apiGetDrivers,
  apiCreateDriver,
  apiGetSchedules,
  apiCreateSchedule,
} from '../../api/client';

export default function TransportationWorkspaceView() {
  const { accessToken, targetInstitutionId, activeRole } = useAuth();

  const isStudent = activeRole === 'STUDENT';
  const isDriver = activeRole === 'DRIVER';
  const canManageFleet = ['SUPER_ADMIN', 'INSTITUTION_ADMIN', 'TRANSPORT_COORDINATOR'].includes(activeRole);

  const [activeTab, setActiveTab] = useState(isStudent || isDriver ? 'schedules' : 'routes');
  const [routes, setRoutes] = useState([]);
  const [vehicles, setVehicles] = useState([]);
  const [drivers, setDrivers] = useState([]);
  const [schedules, setSchedules] = useState([]);

  const [isLoading, setIsLoading] = useState(true);
  const [errorMsg, setErrorMsg] = useState(null);
  const [successMsg, setSuccessMsg] = useState(null);

  // Modals
  const [showRouteModal, setShowRouteModal] = useState(false);
  const [newRouteName, setNewRouteName] = useState('');
  const [newStartLoc, setNewStartLoc] = useState('');
  const [newEndLoc, setNewEndLoc] = useState('');

  const [showVehicleModal, setShowVehicleModal] = useState(false);
  const [newRegNum, setNewRegNum] = useState('');
  const [newBusNum, setNewBusNum] = useState('');
  const [newCapacity, setNewCapacity] = useState(50);

  const [showDriverModal, setShowDriverModal] = useState(false);
  const [newEmpCode, setNewEmpCode] = useState('');
  const [newDriverName, setNewDriverName] = useState('');
  const [newLicense, setNewLicense] = useState('');
  const [newContact, setNewContact] = useState('');

  const availableTabs = isStudent
    ? [{ key: 'schedules', label: `Transit Schedules (${schedules.length})` }]
    : isDriver
    ? [
        { key: 'schedules', label: `Assigned Schedules (${schedules.length})` },
        { key: 'routes', label: `Routes (${routes.length})` },
      ]
    : [
        { key: 'routes', label: `Routes (${routes.length})` },
        { key: 'vehicles', label: `Fleet (${vehicles.length})` },
        { key: 'drivers', label: `Drivers (${drivers.length})` },
        { key: 'schedules', label: `Transit Schedules (${schedules.length})` },
      ];

  const loadData = async () => {
    setIsLoading(true);
    setErrorMsg(null);
    try {
      if (isStudent) {
        const sList = await apiGetSchedules(accessToken, targetInstitutionId).catch(() => []);
        setSchedules(Array.isArray(sList) ? sList : []);
        setRoutes([]);
        setVehicles([]);
        setDrivers([]);
      } else if (isDriver) {
        const [rList, sList] = await Promise.all([
          apiGetRoutes(accessToken, targetInstitutionId).catch(() => []),
          apiGetSchedules(accessToken, targetInstitutionId).catch(() => []),
        ]);
        setRoutes(Array.isArray(rList) ? rList : []);
        setSchedules(Array.isArray(sList) ? sList : []);
        setVehicles([]);
        setDrivers([]);
      } else {
        const [rList, vList, dList, sList] = await Promise.all([
          apiGetRoutes(accessToken, targetInstitutionId).catch(() => []),
          apiGetVehicles(accessToken, targetInstitutionId).catch(() => []),
          apiGetDrivers(accessToken, targetInstitutionId).catch(() => []),
          apiGetSchedules(accessToken, targetInstitutionId).catch(() => []),
        ]);
        setRoutes(Array.isArray(rList) ? rList : []);
        setVehicles(Array.isArray(vList) ? vList : []);
        setDrivers(Array.isArray(dList) ? dList : []);
        setSchedules(Array.isArray(sList) ? sList : []);
      }
    } catch (err) {
      setErrorMsg(err.message || 'Failed to load transportation resources');
    } finally {
      setIsLoading(false);
    }
  };

  useEffect(() => {
    if (isStudent || isDriver) {
      setActiveTab('schedules');
    }
  }, [activeRole]);

  useEffect(() => {
    loadData();
  }, [accessToken, targetInstitutionId, activeRole]);

  const handleCreateRoute = async (e) => {
    e.preventDefault();
    try {
      await apiCreateRoute({
        routeName: newRouteName,
        startLocation: newStartLoc,
        endLocation: newEndLoc,
        stops: [],
      }, accessToken, targetInstitutionId);
      setSuccessMsg(`Route '${newRouteName}' created successfully.`);
      setShowRouteModal(false);
      setNewRouteName('');
      setNewStartLoc('');
      setNewEndLoc('');
      loadData();
    } catch (err) {
      setErrorMsg(err.message);
    }
  };

  const handleCreateVehicle = async (e) => {
    e.preventDefault();
    try {
      await apiCreateVehicle({
        registrationNumber: newRegNum,
        busNumber: newBusNum,
        capacity: Number(newCapacity),
        status: 'ACTIVE',
      }, accessToken, targetInstitutionId);
      setSuccessMsg(`Vehicle '${newBusNum}' added to fleet.`);
      setShowVehicleModal(false);
      setNewRegNum('');
      setNewBusNum('');
      loadData();
    } catch (err) {
      setErrorMsg(err.message);
    }
  };

  const handleCreateDriver = async (e) => {
    e.preventDefault();
    try {
      await apiCreateDriver({
        employeeCode: newEmpCode,
        fullName: newDriverName,
        licenseNumber: newLicense,
        contactNumber: newContact,
      }, accessToken, targetInstitutionId);
      setSuccessMsg(`Driver '${newDriverName}' registered.`);
      setShowDriverModal(false);
      setNewEmpCode('');
      setNewDriverName('');
      setNewLicense('');
      setNewContact('');
      loadData();
    } catch (err) {
      setErrorMsg(err.message);
    }
  };

  return (
    <div style={{ padding: '1.5rem', maxWidth: '1400px', margin: '0 auto' }}>
      {/* Header */}
      <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '1.5rem', flexWrap: 'wrap', gap: '1rem' }}>
        <div>
          <h1 style={{ fontFamily: 'var(--font-serif)', fontSize: '2rem', color: 'var(--color-burgundy)', margin: 0 }}>
            Transportation Workspace
          </h1>
          <p style={{ color: 'var(--color-text-muted)', fontSize: '0.95rem', marginTop: '0.25rem' }}>
            Autonomous Fleet Transit, Driver Allocation & Operational Schedules
          </p>
        </div>

        {canManageFleet && (
          <div style={{ display: 'flex', gap: '0.75rem' }}>
            <button
              onClick={() => setShowRouteModal(true)}
              style={{ padding: '0.6rem 1.25rem', backgroundColor: 'var(--color-burgundy)', color: '#fff', borderRadius: '6px', border: 'none', fontWeight: 600, cursor: 'pointer' }}
            >
              + Add Route
            </button>
            <button
              onClick={() => setShowVehicleModal(true)}
              style={{ padding: '0.6rem 1.25rem', backgroundColor: 'var(--color-canvas-subtle)', color: 'var(--color-text-primary)', borderRadius: '6px', border: '1px solid var(--color-border)', fontWeight: 600, cursor: 'pointer' }}
            >
              + Add Vehicle
            </button>
            <button
              onClick={() => setShowDriverModal(true)}
              style={{ padding: '0.6rem 1.25rem', backgroundColor: 'var(--color-canvas-subtle)', color: 'var(--color-text-primary)', borderRadius: '6px', border: '1px solid var(--color-border)', fontWeight: 600, cursor: 'pointer' }}
            >
              + Add Driver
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
        {availableTabs.map((t) => (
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

      {/* Tab 1: Routes */}
      {activeTab === 'routes' && (
        <div style={{ backgroundColor: 'var(--color-surface)', borderRadius: '8px', border: '1px solid var(--color-border)', overflow: 'hidden' }}>
          <table style={{ width: '100%', borderCollapse: 'collapse', fontSize: '0.9rem' }}>
            <thead>
              <tr style={{ backgroundColor: 'var(--color-canvas-subtle)', borderBottom: '1px solid var(--color-border)' }}>
                <th style={{ padding: '0.75rem 1rem' }}>Route Name</th>
                <th style={{ padding: '0.75rem 1rem' }}>Origin</th>
                <th style={{ padding: '0.75rem 1rem' }}>Destination</th>
                <th style={{ padding: '0.75rem 1rem' }}>Stops Count</th>
                <th style={{ padding: '0.75rem 1rem' }}>Status</th>
              </tr>
            </thead>
            <tbody>
              {routes.length === 0 ? (
                <tr><td colSpan="5" style={{ padding: '2rem', textAlign: 'center', color: 'var(--color-text-muted)' }}>No routes currently configured.</td></tr>
              ) : (
                routes.map((r) => (
                  <tr key={r.id} style={{ borderBottom: '1px solid var(--color-border-subtle)' }}>
                    <td style={{ padding: '0.75rem 1rem', fontWeight: 600 }}>{r.routeName}</td>
                    <td style={{ padding: '0.75rem 1rem' }}>{r.startLocation}</td>
                    <td style={{ padding: '0.75rem 1rem' }}>{r.endLocation}</td>
                    <td style={{ padding: '0.75rem 1rem' }}>{r.stops?.length || 0} stops</td>
                    <td style={{ padding: '0.75rem 1rem' }}>
                      <span style={{ color: r.active ? 'var(--color-success)' : 'var(--color-danger)' }}>
                        {r.active ? 'Active' : 'Inactive'}
                      </span>
                    </td>
                  </tr>
                ))
              )}
            </tbody>
          </table>
        </div>
      )}

      {/* Tab 2: Fleet Vehicles */}
      {activeTab === 'vehicles' && (
        <div style={{ backgroundColor: 'var(--color-surface)', borderRadius: '8px', border: '1px solid var(--color-border)', overflow: 'hidden' }}>
          <table style={{ width: '100%', borderCollapse: 'collapse', fontSize: '0.9rem' }}>
            <thead>
              <tr style={{ backgroundColor: 'var(--color-canvas-subtle)', borderBottom: '1px solid var(--color-border)' }}>
                <th style={{ padding: '0.75rem 1rem' }}>Bus #</th>
                <th style={{ padding: '0.75rem 1rem' }}>Registration Number</th>
                <th style={{ padding: '0.75rem 1rem' }}>Capacity</th>
                <th style={{ padding: '0.75rem 1rem' }}>Operational Status</th>
              </tr>
            </thead>
            <tbody>
              {vehicles.length === 0 ? (
                <tr><td colSpan="4" style={{ padding: '2rem', textAlign: 'center', color: 'var(--color-text-muted)' }}>No fleet vehicles registered.</td></tr>
              ) : (
                vehicles.map((v) => (
                  <tr key={v.id} style={{ borderBottom: '1px solid var(--color-border-subtle)' }}>
                    <td style={{ padding: '0.75rem 1rem', fontWeight: 600 }}>{v.busNumber}</td>
                    <td style={{ padding: '0.75rem 1rem' }}>{v.registrationNumber}</td>
                    <td style={{ padding: '0.75rem 1rem' }}>{v.capacity} passenger seats</td>
                    <td style={{ padding: '0.75rem 1rem' }}>
                      <span
                        style={{
                          padding: '0.2rem 0.5rem',
                          borderRadius: '4px',
                          fontSize: '0.8rem',
                          fontWeight: 600,
                          backgroundColor: v.status === 'ACTIVE' ? 'var(--color-success-bg)' : 'var(--color-warning-bg)',
                          color: v.status === 'ACTIVE' ? 'var(--color-success)' : 'var(--color-warning)',
                        }}
                      >
                        {v.status}
                      </span>
                    </td>
                  </tr>
                ))
              )}
            </tbody>
          </table>
        </div>
      )}

      {/* Tab 3: Drivers */}
      {activeTab === 'drivers' && (
        <div style={{ backgroundColor: 'var(--color-surface)', borderRadius: '8px', border: '1px solid var(--color-border)', overflow: 'hidden' }}>
          <table style={{ width: '100%', borderCollapse: 'collapse', fontSize: '0.9rem' }}>
            <thead>
              <tr style={{ backgroundColor: 'var(--color-canvas-subtle)', borderBottom: '1px solid var(--color-border)' }}>
                <th style={{ padding: '0.75rem 1rem' }}>Employee Code</th>
                <th style={{ padding: '0.75rem 1rem' }}>Full Name</th>
                <th style={{ padding: '0.75rem 1rem' }}>License Number</th>
                <th style={{ padding: '0.75rem 1rem' }}>Contact Number</th>
                <th style={{ padding: '0.75rem 1rem' }}>Status</th>
              </tr>
            </thead>
            <tbody>
              {drivers.length === 0 ? (
                <tr><td colSpan="5" style={{ padding: '2rem', textAlign: 'center', color: 'var(--color-text-muted)' }}>No drivers currently registered.</td></tr>
              ) : (
                drivers.map((d) => (
                  <tr key={d.id} style={{ borderBottom: '1px solid var(--color-border-subtle)' }}>
                    <td style={{ padding: '0.75rem 1rem', fontWeight: 600 }}>{d.employeeCode}</td>
                    <td style={{ padding: '0.75rem 1rem' }}>{d.fullName}</td>
                    <td style={{ padding: '0.75rem 1rem' }}>{d.licenseNumber}</td>
                    <td style={{ padding: '0.75rem 1rem' }}>{d.contactNumber}</td>
                    <td style={{ padding: '0.75rem 1rem' }}>
                      <span style={{ color: d.active ? 'var(--color-success)' : 'var(--color-danger)' }}>
                        {d.active ? 'Active' : 'Inactive'}
                      </span>
                    </td>
                  </tr>
                ))
              )}
            </tbody>
          </table>
        </div>
      )}

      {/* Tab 4: Schedules */}
      {activeTab === 'schedules' && (
        <div style={{ backgroundColor: 'var(--color-surface)', borderRadius: '8px', border: '1px solid var(--color-border)', overflow: 'hidden' }}>
          <table style={{ width: '100%', borderCollapse: 'collapse', fontSize: '0.9rem' }}>
            <thead>
              <tr style={{ backgroundColor: 'var(--color-canvas-subtle)', borderBottom: '1px solid var(--color-border)' }}>
                <th style={{ padding: '0.75rem 1rem' }}>Trip Type</th>
                <th style={{ padding: '0.75rem 1rem' }}>Route</th>
                <th style={{ padding: '0.75rem 1rem' }}>Assigned Bus</th>
                <th style={{ padding: '0.75rem 1rem' }}>Driver</th>
                <th style={{ padding: '0.75rem 1rem' }}>Departure</th>
                <th style={{ padding: '0.75rem 1rem' }}>Arrival</th>
                <th style={{ padding: '0.75rem 1rem' }}>Operating Days</th>
              </tr>
            </thead>
            <tbody>
              {schedules.length === 0 ? (
                <tr><td colSpan="7" style={{ padding: '2rem', textAlign: 'center', color: 'var(--color-text-muted)' }}>No transit schedules published.</td></tr>
              ) : (
                schedules.map((s) => {
                  const r = routes.find((route) => route.id === s.routeId);
                  const v = vehicles.find((vehicle) => vehicle.id === s.vehicleId);
                  const d = drivers.find((driver) => driver.id === s.driverId);
                  return (
                    <tr key={s.id} style={{ borderBottom: '1px solid var(--color-border-subtle)' }}>
                      <td style={{ padding: '0.75rem 1rem', fontWeight: 600 }}>{s.tripType}</td>
                      <td style={{ padding: '0.75rem 1rem' }}>{r?.routeName || s.routeId}</td>
                      <td style={{ padding: '0.75rem 1rem' }}>{v?.busNumber || s.vehicleId}</td>
                      <td style={{ padding: '0.75rem 1rem' }}>{d?.fullName || s.driverId}</td>
                      <td style={{ padding: '0.75rem 1rem' }}>{s.departureTime}</td>
                      <td style={{ padding: '0.75rem 1rem' }}>{s.expectedArrivalTime}</td>
                      <td style={{ padding: '0.75rem 1rem' }}>{Array.from(s.operatingDays || []).join(', ')}</td>
                    </tr>
                  );
                })
              )}
            </tbody>
          </table>
        </div>
      )}

      {/* Modal: Add Route */}
      {showRouteModal && (
        <div style={{ position: 'fixed', inset: 0, backgroundColor: 'rgba(0,0,0,0.5)', display: 'flex', alignItems: 'center', justifyContent: 'center', zIndex: 100 }}>
          <div style={{ backgroundColor: 'var(--color-surface)', padding: '2rem', borderRadius: '8px', width: '420px', maxWidth: '90%' }}>
            <h3 style={{ margin: '0 0 1rem 0', fontFamily: 'var(--font-serif)', color: 'var(--color-burgundy)' }}>New Transit Route</h3>
            <form onSubmit={handleCreateRoute}>
              <div style={{ marginBottom: '1rem' }}>
                <label style={{ display: 'block', fontSize: '0.85rem', marginBottom: '0.25rem' }}>Route Name</label>
                <input
                  type="text"
                  required
                  placeholder="e.g. North Campus Express"
                  value={newRouteName}
                  onChange={(e) => setNewRouteName(e.target.value)}
                  style={{ width: '100%', padding: '0.5rem', borderRadius: '4px', border: '1px solid var(--color-border)' }}
                />
              </div>
              <div style={{ marginBottom: '1rem' }}>
                <label style={{ display: 'block', fontSize: '0.85rem', marginBottom: '0.25rem' }}>Start Location</label>
                <input
                  type="text"
                  required
                  placeholder="e.g. Hebbal Flyover"
                  value={newStartLoc}
                  onChange={(e) => setNewStartLoc(e.target.value)}
                  style={{ width: '100%', padding: '0.5rem', borderRadius: '4px', border: '1px solid var(--color-border)' }}
                />
              </div>
              <div style={{ marginBottom: '1rem' }}>
                <label style={{ display: 'block', fontSize: '0.85rem', marginBottom: '0.25rem' }}>End Location</label>
                <input
                  type="text"
                  required
                  placeholder="e.g. Campus Gate 1"
                  value={newEndLoc}
                  onChange={(e) => setNewEndLoc(e.target.value)}
                  style={{ width: '100%', padding: '0.5rem', borderRadius: '4px', border: '1px solid var(--color-border)' }}
                />
              </div>
              <div style={{ display: 'flex', justifyContent: 'flex-end', gap: '0.5rem', marginTop: '1.5rem' }}>
                <button
                  type="button"
                  onClick={() => setShowRouteModal(false)}
                  style={{ padding: '0.5rem 1rem', background: 'none', border: '1px solid var(--color-border)', borderRadius: '4px', cursor: 'pointer' }}
                >
                  Cancel
                </button>
                <button
                  type="submit"
                  style={{ padding: '0.5rem 1rem', backgroundColor: 'var(--color-burgundy)', color: '#fff', border: 'none', borderRadius: '4px', fontWeight: 600, cursor: 'pointer' }}
                >
                  Save Route
                </button>
              </div>
            </form>
          </div>
        </div>
      )}

      {/* Modal: Add Vehicle */}
      {showVehicleModal && (
        <div style={{ position: 'fixed', inset: 0, backgroundColor: 'rgba(0,0,0,0.5)', display: 'flex', alignItems: 'center', justifyContent: 'center', zIndex: 100 }}>
          <div style={{ backgroundColor: 'var(--color-surface)', padding: '2rem', borderRadius: '8px', width: '420px', maxWidth: '90%' }}>
            <h3 style={{ margin: '0 0 1rem 0', fontFamily: 'var(--font-serif)', color: 'var(--color-burgundy)' }}>Register Fleet Vehicle</h3>
            <form onSubmit={handleCreateVehicle}>
              <div style={{ marginBottom: '1rem' }}>
                <label style={{ display: 'block', fontSize: '0.85rem', marginBottom: '0.25rem' }}>Registration Number</label>
                <input
                  type="text"
                  required
                  placeholder="e.g. KA-04-E-1024"
                  value={newRegNum}
                  onChange={(e) => setNewRegNum(e.target.value)}
                  style={{ width: '100%', padding: '0.5rem', borderRadius: '4px', border: '1px solid var(--color-border)' }}
                />
              </div>
              <div style={{ marginBottom: '1rem' }}>
                <label style={{ display: 'block', fontSize: '0.85rem', marginBottom: '0.25rem' }}>Bus Number / Designation</label>
                <input
                  type="text"
                  required
                  placeholder="e.g. BUS-01"
                  value={newBusNum}
                  onChange={(e) => setNewBusNum(e.target.value)}
                  style={{ width: '100%', padding: '0.5rem', borderRadius: '4px', border: '1px solid var(--color-border)' }}
                />
              </div>
              <div style={{ marginBottom: '1rem' }}>
                <label style={{ display: 'block', fontSize: '0.85rem', marginBottom: '0.25rem' }}>Seating Capacity</label>
                <input
                  type="number"
                  min="1"
                  required
                  value={newCapacity}
                  onChange={(e) => setNewCapacity(e.target.value)}
                  style={{ width: '100%', padding: '0.5rem', borderRadius: '4px', border: '1px solid var(--color-border)' }}
                />
              </div>
              <div style={{ display: 'flex', justifyContent: 'flex-end', gap: '0.5rem', marginTop: '1.5rem' }}>
                <button
                  type="button"
                  onClick={() => setShowVehicleModal(false)}
                  style={{ padding: '0.5rem 1rem', background: 'none', border: '1px solid var(--color-border)', borderRadius: '4px', cursor: 'pointer' }}
                >
                  Cancel
                </button>
                <button
                  type="submit"
                  style={{ padding: '0.5rem 1rem', backgroundColor: 'var(--color-burgundy)', color: '#fff', border: 'none', borderRadius: '4px', fontWeight: 600, cursor: 'pointer' }}
                >
                  Add Vehicle
                </button>
              </div>
            </form>
          </div>
        </div>
      )}

      {/* Modal: Add Driver */}
      {showDriverModal && (
        <div style={{ position: 'fixed', inset: 0, backgroundColor: 'rgba(0,0,0,0.5)', display: 'flex', alignItems: 'center', justifyContent: 'center', zIndex: 100 }}>
          <div style={{ backgroundColor: 'var(--color-surface)', padding: '2rem', borderRadius: '8px', width: '420px', maxWidth: '90%' }}>
            <h3 style={{ margin: '0 0 1rem 0', fontFamily: 'var(--font-serif)', color: 'var(--color-burgundy)' }}>Register Fleet Driver</h3>
            <form onSubmit={handleCreateDriver}>
              <div style={{ marginBottom: '1rem' }}>
                <label style={{ display: 'block', fontSize: '0.85rem', marginBottom: '0.25rem' }}>Employee Code</label>
                <input
                  type="text"
                  required
                  placeholder="e.g. DRV-01"
                  value={newEmpCode}
                  onChange={(e) => setNewEmpCode(e.target.value)}
                  style={{ width: '100%', padding: '0.5rem', borderRadius: '4px', border: '1px solid var(--color-border)' }}
                />
              </div>
              <div style={{ marginBottom: '1rem' }}>
                <label style={{ display: 'block', fontSize: '0.85rem', marginBottom: '0.25rem' }}>Full Name</label>
                <input
                  type="text"
                  required
                  placeholder="e.g. Ramesh Gowda"
                  value={newDriverName}
                  onChange={(e) => setNewDriverName(e.target.value)}
                  style={{ width: '100%', padding: '0.5rem', borderRadius: '4px', border: '1px solid var(--color-border)' }}
                />
              </div>
              <div style={{ marginBottom: '1rem' }}>
                <label style={{ display: 'block', fontSize: '0.85rem', marginBottom: '0.25rem' }}>License Number</label>
                <input
                  type="text"
                  required
                  placeholder="e.g. KA04-2015-12345"
                  value={newLicense}
                  onChange={(e) => setNewLicense(e.target.value)}
                  style={{ width: '100%', padding: '0.5rem', borderRadius: '4px', border: '1px solid var(--color-border)' }}
                />
              </div>
              <div style={{ marginBottom: '1rem' }}>
                <label style={{ display: 'block', fontSize: '0.85rem', marginBottom: '0.25rem' }}>Contact Number</label>
                <input
                  type="text"
                  required
                  placeholder="e.g. +91 98450 12345"
                  value={newContact}
                  onChange={(e) => setNewContact(e.target.value)}
                  style={{ width: '100%', padding: '0.5rem', borderRadius: '4px', border: '1px solid var(--color-border)' }}
                />
              </div>
              <div style={{ display: 'flex', justifyContent: 'flex-end', gap: '0.5rem', marginTop: '1.5rem' }}>
                <button
                  type="button"
                  onClick={() => setShowDriverModal(false)}
                  style={{ padding: '0.5rem 1rem', background: 'none', border: '1px solid var(--color-border)', borderRadius: '4px', cursor: 'pointer' }}
                >
                  Cancel
                </button>
                <button
                  type="submit"
                  style={{ padding: '0.5rem 1rem', backgroundColor: 'var(--color-burgundy)', color: '#fff', border: 'none', borderRadius: '4px', fontWeight: 600, cursor: 'pointer' }}
                >
                  Register Driver
                </button>
              </div>
            </form>
          </div>
        </div>
      )}
    </div>
  );
}
