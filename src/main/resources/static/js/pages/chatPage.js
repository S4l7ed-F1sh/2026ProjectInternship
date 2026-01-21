import { getToken } from '../core/apiClient.js';
import { WsClient } from '../core/wsClient.js';
import { PushClient } from '../core/pushClient.js';
import { on } from '../core/eventBus.js';
import { createChatListItem } from '../ui/chatComponents.js';

/**
 * Chat page module: chat list rendering, message panel rendering, send box wiring, websocket connect.
 * This keeps main.js smaller when other tabs grow.
 */
export class ChatPage {
  constructor({ api, auth } = {}) {
    this.api = api;
    this.auth = auth;

    this.sendBtn = null;
    this.chatInput = null;
    this.messageList = null;
    this.chatList = null;

    this.ws = null;
    this.push = new PushClient();

    this.activeChatTitle = null; // demo only
  }

  initDom() {
    this.sendBtn = document.getElementById('send-btn');
    this.chatInput = document.getElementById('chat-input');
    this.messageList = document.querySelector('#chat-message-list .space-y-4');
    this.chatList = document.getElementById('chat-contact-list');

    this.bindSendBox();
    this.bindPushEvents();
  }

  bindSendBox() {
    this.sendBtn?.addEventListener('click', () => {
      if (!this.chatInput || !this.messageList) return;
      const text = this.chatInput.value.trim();
      if (!text) return;

      const dto = { content: text, type: 'TEXT', timestamp: new Date().toISOString() };
      this.appendMessage(dto, false);
      this.ws?.send(dto);
      this.chatInput.value = '';
    });
  }

  bindPushEvents() {
    on('message:incoming', (msg) => this.appendMessage(msg, true));
    on('message:recall', (msg) => {
      this.appendMessage({ content: `消息已撤回: ${msg.recalledMessageId || msg.id || ''}`, timestamp: msg.timestamp }, true);
    });
    on('chat:update', (msg) => {
      this.appendMessage({ content: `聊天更新: ${msg.title || msg.type || ''}`, timestamp: msg.timestamp }, true);
    });
    on('friend:update', (msg) => {
      this.appendMessage({ content: `好友更新: ${msg.title || msg.type || ''}`, timestamp: msg.timestamp }, true);
    });
  }

  appendMessage(msg, incoming = false) {
    if (!this.messageList) return;
    const bubble = document.createElement('div');
    bubble.className = 'message-bubble max-w-xs md:max-w-md lg:max-w-lg p-4 rounded-2xl ' + (incoming ? 'bg-gray-100' : 'bg-indigo-100 self-end');
    const text = typeof msg === 'string' ? msg : (msg.content || JSON.stringify(msg));
    bubble.innerHTML = `<p>${text}</p><p class="text-xs text-gray-500 mt-1">${msg.timestamp || '本地'}</p>`;
    this.messageList.appendChild(bubble);
    this.messageList.parentElement?.scrollTo({ top: this.messageList.parentElement.scrollHeight, behavior: 'smooth' });
  }

  renderDemoChatList() {
    const list = this.chatList;
    if (!list) return;

    list.innerHTML = '';
    const sample = [
      { title: '好友名称', subtitle: '最新消息预览...', time: '12:30', active: true, type: 'user', hasUnread: true },
      { title: '群聊示例', subtitle: '群消息预览...', time: '11:05', active: false, type: 'group', hasUnread: false },
    ];

    sample.forEach((item) => {
      const node = createChatListItem({
        ...item,
        onClick: () => {
          this.activeChatTitle = item.title;
          this.appendMessage({ content: `加载 ${item.title} 的消息...`, timestamp: new Date().toISOString() }, true);
        }
      });
      list.appendChild(node);
    });
  }

  async connectWs({ api } = {}) {
    const token = getToken();
    const me = await (api?.user?.me?.() ?? Promise.resolve(null)).catch(() => null);
    if (!token || !me) return;

    this.ws = new WsClient({
      token,
      userId: me.id || me.userId,
      onMessage: (msg) => this.appendMessage(msg, true)
    });

    this.ws.connect();
    this.push.connect();
  }
}
