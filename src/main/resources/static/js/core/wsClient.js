import { AppConfig } from './config.js';

export class WsClient {
  constructor({ token, userId, onOpen, onClose, onError, onMessage } = {}) {
    this.token = token;
    this.userId = userId;
    this.onOpen = onOpen;
    this.onClose = onClose;
    this.onError = onError;
    this.onMessage = onMessage;
    this.ws = null;
  }

  connect() {
    const url = AppConfig.wsBase;
    this.ws = new WebSocket(url);
    this.ws.addEventListener('open', () => {
      this._sendHandshake();
      this.onOpen && this.onOpen();
    });
    this.ws.addEventListener('message', (evt) => {
      const decoded = this._decode(evt.data);
      this.onMessage && this.onMessage(decoded);
    });
    this.ws.addEventListener('close', (evt) => this.onClose && this.onClose(evt));
    this.ws.addEventListener('error', (evt) => this.onError && this.onError(evt));
  }

  send(dto) {
    if (!this.ws || this.ws.readyState !== WebSocket.OPEN) return;
    const encoded = this._encode(dto);
    this.ws.send(encoded);
  }

  _sendHandshake() {
    const handshake = { token: this.token, userId: this.userId };
    this.send(handshake);
  }

  _encode(obj) {
    const json = JSON.stringify(obj);
    return btoa(json); // 与服务端一致的“简单加密”
  }

  _decode(text) {
    try {
      const json = atob(text);
      return JSON.parse(json);
    } catch (e) {
      return text;
    }
  }
}

