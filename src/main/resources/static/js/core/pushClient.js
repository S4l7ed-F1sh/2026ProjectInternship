import { WsClient } from './wsClient.js';
import { getToken } from './http.js';
import { emit, emitAsync } from './eventBus.js';
import { pushHandlers, handleUnknown } from './pushMap.js';

/**
 * 服务端推送 -> 按映射表分发（仅数字指令，不含参数）。
 */
export class PushClient {
  constructor() {
    this.ws = null;
  }

  async connect() {
    const token = getToken();
    if (!token) return;
    this.ws = new WsClient({
      token,
      onMessage: (msg) => this.handleIncoming(msg),
    });
    this.ws.connect();
  }

  async handleIncoming(msg) {
    if (msg === undefined || msg === null) return;
    emit('push:raw', msg);
    const code = typeof msg === 'number' ? msg : msg.type ?? msg; // 兼容传入纯数字或包裹 {type}
    const handler = pushHandlers[code];
    if (handler) {
      await handler(code);
    } else {
      await handleUnknown(msg);
    }
    await emitAsync('push:handled', msg);
  }

  send(dto) {
    this.ws?.send(dto);
  }
}
