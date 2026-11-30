/**
 * REST API Client for NIYOJANA
 * Base URL defaults to '/api/v1' which is proxied to http://localhost:8081 in dev mode
 */
const BASE_URL = import.meta.env.VITE_API_BASE_URL || '/api/v1';

/**
 * Universal authenticated fetch helper
 */
async function authFetch(endpoint, { method = 'GET', body = null, headers = {}, accessToken = null, targetInstitutionId = null } = {}) {
  const reqHeaders = {
    'Accept': 'application/json',
    ...headers,
  };

  if (body && !reqHeaders['Content-Type']) {
    reqHeaders['Content-Type'] = 'application/json';
  }

  if (accessToken) {
    reqHeaders['Authorization'] = `Bearer ${accessToken}`;
  }

  if (targetInstitutionId) {
    reqHeaders['X-Target-Institution-Id'] = targetInstitutionId;
  }

  const response = await fetch(`${BASE_URL}${endpoint}`, {
    method,
    headers: reqHeaders,
    credentials: 'include',
    body: body ? JSON.stringify(body) : undefined,
  });

  const data = await response.json().catch(() => null);

  if (!response.ok) {
    const errorMsg = data?.message || data?.error || `Request failed with HTTP ${response.status}`;
    const err = new Error(errorMsg);
    err.status = response.status;
    err.data = data;
    throw err;
  }

  return data;
}

// =========================================================================
// Health & System
// =========================================================================

export async function fetchHealth() {
  const response = await fetch(`${BASE_URL}/health`, {
    headers: { 'Content-Type': 'application/json', 'Accept': 'application/json' },
  });
  if (!response.ok) {
    throw new Error(`Health check failed with HTTP ${response.status}`);
  }
  return response.json();
}

// =========================================================================
// Authentication
// =========================================================================

export async function apiLogin({ usernameOrEmail, password }) {
  const response = await fetch(`${BASE_URL}/auth/login`, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json', 'Accept': 'application/json' },
    credentials: 'include',
    body: JSON.stringify({ usernameOrEmail, password }),
  });
  const data = await response.json().catch(() => null);
  if (!response.ok) {
    throw new Error(data?.message || data?.error || `Authentication failed (HTTP ${response.status})`);
  }
  return data;
}

export async function apiRefreshToken() {
  const response = await fetch(`${BASE_URL}/auth/refresh`, {
    method: 'POST',
    headers: { 'Accept': 'application/json' },
    credentials: 'include',
  });
  const data = await response.json().catch(() => null);
  if (!response.ok) {
    throw new Error(data?.message || 'Session refresh failed');
  }
  return data;
}

export async function apiLogout(accessToken = null) {
  const headers = { 'Accept': 'application/json' };
  if (accessToken) {
    headers['Authorization'] = `Bearer ${accessToken}`;
  }
  try {
    const response = await fetch(`${BASE_URL}/auth/logout`, {
      method: 'POST',
      headers,
      credentials: 'include',
    });
    return response.ok;
  } catch (err) {
    console.warn('Backend logout call returned error:', err);
    return false;
  }
}

export async function apiGetMe(accessToken) {
  return authFetch('/auth/me', { accessToken });
}

export async function apiChangePassword({ oldPassword, newPassword }, accessToken) {
  return authFetch('/auth/change-password', {
    method: 'POST',
    body: { oldPassword, newPassword },
    accessToken,
  });
}

// =========================================================================
// Institutions & Global Administration
// =========================================================================

export async function apiGetInstitutions(accessToken, targetInstitutionId = null) {
  return authFetch('/institutions', { accessToken, targetInstitutionId });
}

export async function apiGetInstitutionById(id, accessToken, targetInstitutionId = null) {
  return authFetch(`/institutions/${id}`, { accessToken, targetInstitutionId });
}

export async function apiCreateInstitution(data, accessToken) {
  return authFetch('/institutions', { method: 'POST', body: data, accessToken });
}

export async function apiUpdateInstitution(id, data, accessToken) {
  return authFetch(`/institutions/${id}`, { method: 'PUT', body: data, accessToken });
}

export async function apiDeleteInstitution(id, accessToken) {
  return authFetch(`/institutions/${id}`, { method: 'DELETE', accessToken });
}

export async function apiGetGlobalStats(accessToken) {
  return authFetch('/global/stats', { accessToken });
}

// =========================================================================
// Education Workspace
// =========================================================================

export async function apiGetClasses(accessToken, targetInstitutionId = null) {
  return authFetch('/education/classes', { accessToken, targetInstitutionId });
}

export async function apiCreateClass(data, accessToken, targetInstitutionId = null) {
  return authFetch('/education/classes', { method: 'POST', body: data, accessToken, targetInstitutionId });
}

export async function apiUpdateClass(id, data, accessToken, targetInstitutionId = null) {
  return authFetch(`/education/classes/${id}`, { method: 'PUT', body: data, accessToken, targetInstitutionId });
}

export async function apiDeleteClass(id, accessToken, targetInstitutionId = null) {
  return authFetch(`/education/classes/${id}`, { method: 'DELETE', accessToken, targetInstitutionId });
}

export async function apiGetRooms(accessToken, targetInstitutionId = null) {
  return authFetch('/education/rooms', { accessToken, targetInstitutionId });
}

export async function apiCreateRoom(data, accessToken, targetInstitutionId = null) {
  return authFetch('/education/rooms', { method: 'POST', body: data, accessToken, targetInstitutionId });
}

export async function apiUpdateRoom(id, data, accessToken, targetInstitutionId = null) {
  return authFetch(`/education/rooms/${id}`, { method: 'PUT', body: data, accessToken, targetInstitutionId });
}

export async function apiDeleteRoom(id, accessToken, targetInstitutionId = null) {
  return authFetch(`/education/rooms/${id}`, { method: 'DELETE', accessToken, targetInstitutionId });
}

export async function apiGetSubjects(accessToken, targetInstitutionId = null) {
  return authFetch('/education/subjects', { accessToken, targetInstitutionId });
}

export async function apiCreateSubject(data, accessToken, targetInstitutionId = null) {
  return authFetch('/education/subjects', { method: 'POST', body: data, accessToken, targetInstitutionId });
}

export async function apiUpdateSubject(id, data, accessToken, targetInstitutionId = null) {
  return authFetch(`/education/subjects/${id}`, { method: 'PUT', body: data, accessToken, targetInstitutionId });
}

export async function apiDeleteSubject(id, accessToken, targetInstitutionId = null) {
  return authFetch(`/education/subjects/${id}`, { method: 'DELETE', accessToken, targetInstitutionId });
}

export async function apiGetTeachers(accessToken, targetInstitutionId = null) {
  return authFetch('/education/teachers', { accessToken, targetInstitutionId });
}

export async function apiCreateTeacher(data, accessToken, targetInstitutionId = null) {
  return authFetch('/education/teachers', { method: 'POST', body: data, accessToken, targetInstitutionId });
}

export async function apiUpdateTeacher(id, data, accessToken, targetInstitutionId = null) {
  return authFetch(`/education/teachers/${id}`, { method: 'PUT', body: data, accessToken, targetInstitutionId });
}

export async function apiDeleteTeacher(id, accessToken, targetInstitutionId = null) {
  return authFetch(`/education/teachers/${id}`, { method: 'DELETE', accessToken, targetInstitutionId });
}

export async function apiGetTimeSlots(accessToken, targetInstitutionId = null) {
  return authFetch('/education/timeslots', { accessToken, targetInstitutionId });
}

export async function apiCreateTimeSlot(data, accessToken, targetInstitutionId = null) {
  return authFetch('/education/timeslots', { method: 'POST', body: data, accessToken, targetInstitutionId });
}

export async function apiUpdateTimeSlot(id, data, accessToken, targetInstitutionId = null) {
  return authFetch(`/education/timeslots/${id}`, { method: 'PUT', body: data, accessToken, targetInstitutionId });
}

export async function apiDeleteTimeSlot(id, accessToken, targetInstitutionId = null) {
  return authFetch(`/education/timeslots/${id}`, { method: 'DELETE', accessToken, targetInstitutionId });
}

export async function apiGetConstraints(accessToken, targetInstitutionId = null) {
  return authFetch('/education/constraints', { accessToken, targetInstitutionId });
}

export async function apiCreateConstraint(data, accessToken, targetInstitutionId = null) {
  return authFetch('/education/constraints', { method: 'POST', body: data, accessToken, targetInstitutionId });
}

export async function apiConfirmConstraint(id, accessToken, targetInstitutionId = null) {
  return authFetch(`/education/constraints/${id}/confirm`, { method: 'POST', accessToken, targetInstitutionId });
}

export async function apiUpdateConstraint(id, data, accessToken, targetInstitutionId = null) {
  return authFetch(`/education/constraints/${id}`, { method: 'PUT', body: data, accessToken, targetInstitutionId });
}

export async function apiDeleteConstraint(id, accessToken, targetInstitutionId = null) {
  return authFetch(`/education/constraints/${id}`, { method: 'DELETE', accessToken, targetInstitutionId });
}

export async function apiGetConstraintAudit(id, accessToken, targetInstitutionId = null) {
  return authFetch(`/education/constraints/${id}/audit`, { accessToken, targetInstitutionId });
}

export async function apiGenerateTimetable(data, accessToken, targetInstitutionId = null) {
  return authFetch('/timetables/generate', { method: 'POST', body: data, accessToken, targetInstitutionId });
}

export async function apiGetJobStatus(jobId, accessToken, targetInstitutionId = null) {
  return authFetch(`/timetables/jobs/${jobId}`, { accessToken, targetInstitutionId });
}

export async function apiGetTimetable(id, accessToken, targetInstitutionId = null) {
  return authFetch(`/timetables/${id}`, { accessToken, targetInstitutionId });
}

export async function apiListTimetables(params = {}, accessToken, targetInstitutionId = null) {
  const query = new URLSearchParams(params).toString();
  return authFetch(`/timetables${query ? `?${query}` : ''}`, { accessToken, targetInstitutionId });
}

export async function apiPublishTimetable(id, accessToken, targetInstitutionId = null) {
  return authFetch(`/timetables/${id}/publish`, { method: 'POST', accessToken, targetInstitutionId });
}

// =========================================================================
// Transportation Workspace
// =========================================================================

export async function apiGetRoutes(accessToken, targetInstitutionId = null) {
  return authFetch('/transport/routes', { accessToken, targetInstitutionId });
}

export async function apiCreateRoute(data, accessToken, targetInstitutionId = null) {
  return authFetch('/transport/routes', { method: 'POST', body: data, accessToken, targetInstitutionId });
}

export async function apiUpdateRoute(id, data, accessToken, targetInstitutionId = null) {
  return authFetch(`/transport/routes/${id}`, { method: 'PUT', body: data, accessToken, targetInstitutionId });
}

export async function apiDeleteRoute(id, accessToken, targetInstitutionId = null) {
  return authFetch(`/transport/routes/${id}`, { method: 'DELETE', accessToken, targetInstitutionId });
}

export async function apiGetVehicles(accessToken, targetInstitutionId = null) {
  return authFetch('/transport/vehicles', { accessToken, targetInstitutionId });
}

export async function apiCreateVehicle(data, accessToken, targetInstitutionId = null) {
  return authFetch('/transport/vehicles', { method: 'POST', body: data, accessToken, targetInstitutionId });
}

export async function apiUpdateVehicle(id, data, accessToken, targetInstitutionId = null) {
  return authFetch(`/transport/vehicles/${id}`, { method: 'PUT', body: data, accessToken, targetInstitutionId });
}

export async function apiDeleteVehicle(id, accessToken, targetInstitutionId = null) {
  return authFetch(`/transport/vehicles/${id}`, { method: 'DELETE', accessToken, targetInstitutionId });
}

export async function apiGetDrivers(accessToken, targetInstitutionId = null) {
  return authFetch('/transport/drivers', { accessToken, targetInstitutionId });
}

export async function apiCreateDriver(data, accessToken, targetInstitutionId = null) {
  return authFetch('/transport/drivers', { method: 'POST', body: data, accessToken, targetInstitutionId });
}

export async function apiUpdateDriver(id, data, accessToken, targetInstitutionId = null) {
  return authFetch(`/transport/drivers/${id}`, { method: 'PUT', body: data, accessToken, targetInstitutionId });
}

export async function apiDeleteDriver(id, accessToken, targetInstitutionId = null) {
  return authFetch(`/transport/drivers/${id}`, { method: 'DELETE', accessToken, targetInstitutionId });
}

export async function apiGetSchedules(accessToken, targetInstitutionId = null) {
  return authFetch('/transport/schedules', { accessToken, targetInstitutionId });
}

export async function apiCreateSchedule(data, accessToken, targetInstitutionId = null) {
  return authFetch('/transport/schedules', { method: 'POST', body: data, accessToken, targetInstitutionId });
}

export async function apiUpdateSchedule(id, data, accessToken, targetInstitutionId = null) {
  return authFetch(`/transport/schedules/${id}`, { method: 'PUT', body: data, accessToken, targetInstitutionId });
}

export async function apiDeleteSchedule(id, accessToken, targetInstitutionId = null) {
  return authFetch(`/transport/schedules/${id}`, { method: 'DELETE', accessToken, targetInstitutionId });
}

// =========================================================================
// Personal Workspace (Strictly isolated by userId ownership)
// =========================================================================

export async function apiGetPersonalEvents(accessToken) {
  return authFetch('/personal/events', { accessToken });
}

export async function apiCreatePersonalEvent(data, accessToken) {
  return authFetch('/personal/events', { method: 'POST', body: data, accessToken });
}

export async function apiUpdatePersonalEvent(id, data, accessToken) {
  return authFetch(`/personal/events/${id}`, { method: 'PUT', body: data, accessToken });
}

export async function apiDeletePersonalEvent(id, accessToken) {
  return authFetch(`/personal/events/${id}`, { method: 'DELETE', accessToken });
}
