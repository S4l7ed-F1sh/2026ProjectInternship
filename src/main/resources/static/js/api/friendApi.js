import { request } from '../core/http.js';

export const friendApi = {
  sendFriendRequest: (dto) => request('/friends/request', { method: 'POST', body: JSON.stringify(dto) }),
  getFriendRequests: (status) => request(`/friends/requests?${new URLSearchParams({ status })}`, { method: 'GET' }),
  acceptFriendRequest: (friendshipId) => request(`/friends/accept/${encodeURIComponent(friendshipId)}`, { method: 'POST' }),
  rejectFriendRequest: (friendshipId) => request(`/friends/reject/${encodeURIComponent(friendshipId)}`, { method: 'POST' }),
  getFriends: (query) => request(`/friends?${new URLSearchParams(query || {})}`, { method: 'GET' }),
  getFriendship: (userId, friendId) => request(`/friends/relationship?${new URLSearchParams({ userId, friendId })}`, { method: 'GET' }),
  updateFriend: (friendId, dto) => request(`/friends/${encodeURIComponent(friendId)}`, { method: 'PUT', body: JSON.stringify(dto) }),
  deleteFriend: (friendId) => request(`/friends/${encodeURIComponent(friendId)}`, { method: 'DELETE' }),
  blockUser: (targetId) => request(`/friends/block/${encodeURIComponent(targetId)}`, { method: 'POST' }),
  unblockUser: (targetId) => request(`/friends/unblock/${encodeURIComponent(targetId)}`, { method: 'POST' }),
  searchFriends: (keyword) => request(`/friends/search?${new URLSearchParams({ keyword })}`, { method: 'GET' }),
  isFriend: (userId, friendId) => request(`/friends/is-friend?${new URLSearchParams({ userId, friendId })}`, { method: 'GET' }),
};

