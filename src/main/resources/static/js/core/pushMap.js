// 映射表：后端推送的数字指令 -> 前端处理逻辑（仅数字，无附带参数）
import { emit, emitAsync } from './eventBus.js';

// 1=CHAT_LIST, 2=CHAT_HISTORY, 3=FRIEND_LIST, 4=FRIEND_REQUESTS
export const pushHandlers = {
  1: async (code) => emitAsync('chat:list', { code }),
  2: async (code) => emitAsync('message:history', { code }),
  3: async (code) => emitAsync('friend:list', { code }),
  4: async (code) => emitAsync('friend:requests', { code }),
};

export const handleUnknown = async (msg) => emitAsync('misc', msg);
