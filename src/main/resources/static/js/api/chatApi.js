import { request } from '../core/http.js';

export const chatApi = {
  createPrivateChat: (dto) => request('/chats/private', { method: 'POST', body: JSON.stringify(dto) }),
  createGroupChat: (dto) => request('/chats/group', { method: 'POST', body: JSON.stringify(dto) }),
  getUserChats: () => request('/chats', { method: 'GET' }),
  getChat: (chatId) => request(`/chats/${encodeURIComponent(chatId)}`, { method: 'GET' }),
  updateChat: (chatId, dto) => request(`/chats/${encodeURIComponent(chatId)}`, { method: 'PUT', body: JSON.stringify(dto) }),
  addMember: (chatId, dto) => request(`/chats/${encodeURIComponent(chatId)}/members`, { method: 'POST', body: JSON.stringify(dto) }),
  removeMember: (chatId, targetUserId, operatorId) => request(`/chats/${encodeURIComponent(chatId)}/members/${encodeURIComponent(targetUserId)}?${new URLSearchParams({ operatorId })}`, { method: 'DELETE' }),
  updateMember: (chatId, targetUserId, dto) => request(`/chats/${encodeURIComponent(chatId)}/members/${encodeURIComponent(targetUserId)}`, { method: 'PUT', body: JSON.stringify(dto) }),
  getChatMembers: (chatId) => request(`/chats/${encodeURIComponent(chatId)}/members`, { method: 'GET' }),
  leaveChat: (chatId, userId) => request(`/chats/${encodeURIComponent(chatId)}/leave?${new URLSearchParams({ userId })}`, { method: 'POST' }),
  disbandChat: (chatId, operatorId) => request(`/chats/${encodeURIComponent(chatId)}?${new URLSearchParams({ operatorId })}`, { method: 'DELETE' }),
  updateChatSettings: (chatId, dto) => request(`/chats/${encodeURIComponent(chatId)}/update-chat-settings`, { method: 'POST', body: JSON.stringify(dto) }),
};

