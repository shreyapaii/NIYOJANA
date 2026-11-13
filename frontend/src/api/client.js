/**
 * REST API Client for NIYOJANA
 * Base URL defaults to '/api' which is proxied to http://localhost:8080 in dev mode
 */
const BASE_URL = import.meta.env.VITE_API_BASE_URL || '/api/v1';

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
