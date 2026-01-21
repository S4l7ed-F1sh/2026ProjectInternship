import { request } from '../core/http.js';

export const userApi = {
  login: (identifier, password) => request('/users/login', { method: 'POST', body: JSON.stringify({ identifier, password }) }),
  register: (payload) => request('/users/register', { method: 'POST', body: JSON.stringify(payload) }),
  logout: () => request('/users/logout', { method: 'POST' }),
  me: () => request('/users/me', { method: 'GET' }),
  getUser: (userId) => request(`/users/${encodeURIComponent(userId)}`, { method: 'GET' }),
  updateProfile: (userId, dto) => request(`/users/${encodeURIComponent(userId)}/profile`, { method: 'PUT', body: JSON.stringify(dto) }),
  updateStatus: (userId, dto) => request(`/users/${encodeURIComponent(userId)}/status`, { method: 'PUT', body: JSON.stringify(dto) }),
  updatePassword: (userId, dto) => request(`/users/${encodeURIComponent(userId)}/password`, { method: 'PUT', body: JSON.stringify(dto) }),
  searchUsers: (keyword, page = 0, size = 20) => request(`/users/search?${new URLSearchParams({ keyword, page, size })}`, { method: 'GET' }),
  getUsersByIds: (userIds = []) => request(`/users/batch?${new URLSearchParams({ userIds: userIds.join(',') })}`, { method: 'GET' }),
  existsById: (userId) => request(`/users/${encodeURIComponent(userId)}/exists`, { method: 'GET' }),
};

