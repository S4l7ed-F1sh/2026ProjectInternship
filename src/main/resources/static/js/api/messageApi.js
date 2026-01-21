import { request } from '../core/http.js';

export const messageApi = {
  sendMessage: (payload) => request('/messages', { method: 'POST', body: JSON.stringify(payload) }),
  getChatHistory: ({ chatId, page = 0, size = 50, before, after }) => {
    const params = new URLSearchParams({ page, size });
    if (before) params.set('before', before);
    if (after) params.set('after', after);
    return request(`/messages/chat/${encodeURIComponent(chatId)}?${params}`, { method: 'GET' });
  },
  forwardMessage: (messageId, targetChatIds = []) => request(`/messages/${encodeURIComponent(messageId)}/forward?${new URLSearchParams({ targetChatIds: targetChatIds.join(',') })}`, { method: 'POST' }),
  deleteMessage: (messageId, { userId, chatId }) => request(`/messages/${encodeURIComponent(messageId)}?${new URLSearchParams({ userId, chatId })}`, { method: 'DELETE' }),
  markAsRead: (messageId) => request(`/messages/${encodeURIComponent(messageId)}/read`, { method: 'POST' }),
  markChatAsRead: (chatId) => request(`/messages/chat/${encodeURIComponent(chatId)}/read`, { method: 'POST' }),
  getUnread: () => request('/messages/unread', { method: 'GET' }),
  getChatUnread: (chatId) => request(`/messages/chat/${encodeURIComponent(chatId)}/unread`, { method: 'GET' }),
  searchMessages: ({ keyword, page = 0, size = 50 }) => request(`/messages/search?${new URLSearchParams({ keyword, page, size })}`, { method: 'GET' }),
};

