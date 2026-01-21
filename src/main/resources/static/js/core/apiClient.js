import { setToken, getToken } from './http.js';
import { userApi } from '../api/userApi.js';
import { chatApi } from '../api/chatApi.js';
import { messageApi } from '../api/messageApi.js';
import { friendApi } from '../api/friendApi.js';

export { setToken, getToken };

export const api = {
  user: userApi,
  chat: chatApi,
  message: messageApi,
  friend: friendApi,
};
