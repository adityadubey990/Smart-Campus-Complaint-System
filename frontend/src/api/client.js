// Thin wrapper around fetch. Uses HTTP Basic credentials kept in sessionStorage (cleared on tab close/logout).
const BASE = import.meta.env.VITE_API_BASE_URL || '';

let credentials = null;

export function setCredentials(email, password) {
  credentials = btoa(`${email}:${password}`);
  sessionStorage.setItem('auth', credentials);
}

export function loadCredentials() {
  credentials = sessionStorage.getItem('auth');
  return credentials;
}

export function clearCredentials() {
  credentials = null;
  sessionStorage.removeItem('auth');
}

async function request(method, path, body) {
  const headers = { 'Content-Type': 'application/json' };
  if (credentials) headers.Authorization = `Basic ${credentials}`;
  const res = await fetch(`${BASE}${path}`, {
    method,
    headers,
    body: body ? JSON.stringify(body) : undefined,
  });
  const text = await res.text();
  const data = text ? JSON.parse(text) : null;
  if (!res.ok) {
    const err = new Error(data?.message || `Request failed (${res.status})`);
    err.status = res.status;
    throw err;
  }
  return data;
}

export const api = {
  register: (payload) => request('POST', '/api/students/register', payload),
  login: (payload) => request('POST', '/api/auth/login', payload),
  categories: () => request('GET', '/api/categories'),
  submitComplaint: (payload) => request('POST', '/api/complaints', payload),
  complaints: (status) => request('GET', `/api/complaints${status ? `?status=${status}` : ''}`),
  complaint: (id) => request('GET', `/api/complaints/${encodeURIComponent(id)}`),
  updateStatus: (id, status, remarks) => request('PUT', `/api/complaints/${id}/status`, { status, remarks }),
  assign: (id, staffId) => request('PUT', `/api/complaints/${id}/assign`, { staffId }),
  dashboard: () => request('GET', '/api/complaints/dashboard'),
  staff: () => request('GET', '/api/staff'),
  addStaff: (payload) => request('POST', '/api/staff', payload),
  addCategory: (payload) => request('POST', '/api/categories', payload),
};
