/**
 * REST API Client for NIYOJANA
 * Base URL defaults to '/api/v1' which is proxied to http://localhost:8081 in dev mode
 */
const BASE_URL = import.meta.env.VITE_API_BASE_URL || '/api/v1';

/**
 * Health Check Endpoint probe
 */
export async function fetchHealth() {
  const response = await fetch(`${BASE_URL}/health`, {
    headers: {
      'Content-Type': 'application/json',
      'Accept': 'application/json',
    },
  });

  if (!response.ok) {
    throw new Error(`Health check failed with HTTP ${response.status}`);
  }

  return response.json();
}

/**
 * Authentication: Login via POST /api/v1/auth/login
 * Passes credentials to Spring Boot backend and receives access token + sets HTTP-only refresh cookie
 */
export async function apiLogin({ usernameOrEmail, password }) {
  const response = await fetch(`${BASE_URL}/auth/login`, {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
      'Accept': 'application/json',
    },
    credentials: 'include', // Ensures HTTP-only refresh cookie is accepted
    body: JSON.stringify({ usernameOrEmail, password }),
  });

  const data = await response.json().catch(() => null);

  if (!response.ok) {
    const errorMsg = data?.message || data?.error || `Authentication failed (HTTP ${response.status})`;
    throw new Error(errorMsg);
  }

  return data;
}

/**
 * Authentication: Token Refresh via POST /api/v1/auth/refresh
 * Transmits HTTP-only cookie to receive new JWT access token
 */
export async function apiRefreshToken() {
  const response = await fetch(`${BASE_URL}/auth/refresh`, {
    method: 'POST',
    headers: {
      'Accept': 'application/json',
    },
    credentials: 'include',
  });

  const data = await response.json().catch(() => null);

  if (!response.ok) {
    throw new Error(data?.message || 'Session refresh failed');
  }

  return data;
}

/**
 * Authentication: Logout via POST /api/v1/auth/logout
 * Revokes current session on backend and clears refresh cookie
 */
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
