// src/shared/api.js
export const API_BASE = import.meta.env.VITE_API_BASE || 'http://localhost:8080/api';

export class ApiError extends Error {
  constructor(message, status, body) {
    super(message);
    this.name = 'ApiError';
    this.status = status;
    this.body = body;
  }
}

export async function api(path, options = {}) {
  const headers = new Headers(options.headers || {});

  // Only set Content-Type to application/json if not FormData
  if (!(options.body instanceof FormData)) {
    headers.set('Content-Type', 'application/json');
  }

  const token = localStorage.getItem('token');
  if (token) headers.set('X-Auth-Token', token);

  const res = await fetch(`${API_BASE}${path}`, { ...options, headers });

  const ct = res.headers.get('content-type') || '';
  const isJson = ct.includes('application/json');
  const payload = isJson ? await res.json().catch(() => ({})) : await res.text();

  // Handle error responses
  if (!res.ok) {

    if (res.status === 401) localStorage.removeItem('token');
    const message = isJson ? (payload.error || payload.message || res.statusText) : String(payload || res.statusText);
    throw new ApiError(message, res.status, payload);
  }

  return isJson ? payload : { data: payload };
}
