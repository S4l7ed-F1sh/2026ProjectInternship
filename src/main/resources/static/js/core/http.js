import { AppConfig } from './config.js';

const storageKey = 'auth_token';

export function setToken(token) {
  localStorage.setItem(storageKey, token || '');
}

export function getToken() {
  return localStorage.getItem(storageKey) || '';
}

export async function request(path, options = {}) {
  const headers = new Headers(options.headers || {});
  headers.set('Content-Type', 'application/json');
  const token = getToken();
  if (token) headers.set('Authorization', token);
  const resp = await fetch(`${AppConfig.apiBase}${path}`, {
    ...options,
    headers,
  });
  if (!resp.ok) {
    const text = await resp.text();
    throw new Error(text || `HTTP ${resp.status}`);
  }
  return resp.json();
}

export function buildQuery(params = {}) {
  const qs = new URLSearchParams();
  Object.entries(params).forEach(([k, v]) => {
    if (v === undefined || v === null || v === '') return;
    qs.set(k, v);
  });
  const query = qs.toString();
  return query ? `?${query}` : '';
}
