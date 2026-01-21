import '../core/config.js';
import { api } from '../core/apiClient.js';
import { createAvatarIcon } from '../ui/components.js';
import { ChatPage } from './chatPage.js';
import { on } from '../core/eventBus.js';

function ensureCssLoaded() {
  const ensure = (href) => {
    if (document.querySelector(`link[data-dyn-css="${href}"]`)) return;
    const link = document.createElement('link');
    link.rel = 'stylesheet';
    link.href = href;
    link.setAttribute('data-dyn-css', href);
    document.head.appendChild(link);
  };
  // shared icon styles + chat styles
  ensure('./css/ui-components.css');
  ensure('./css/chat-components.css');
}

(() => {
  const sections = {
    chat: document.getElementById('chat-section'),
    friends: document.getElementById('friends-section'),
    search: document.getElementById('search-section'),
    settings: document.getElementById('settings-section')
  };
  const buttons = {
    chat: document.getElementById('chat-btn'),
    friends: document.getElementById('friends-btn'),
    search: document.getElementById('search-btn'),
    settings: document.getElementById('settings-btn')
  };
  const pageTitle = document.getElementById('page-title');

  const chatPage = new ChatPage({ api });

  function initFriendsSection() {
    const listEl = document.getElementById('friend-list');
    const detailEl = document.getElementById('friend-detail');
    const searchInput = document.getElementById('friend-search');
    if (!listEl || !detailEl) return;

    let friendsCache = [];
    let keyword = '';

    const renderList = (items = []) => {
      listEl.innerHTML = '';
      if (!items.length) {
        listEl.innerHTML = '<div class="p-3 rounded-lg bg-gray-100 text-sm text-gray-500">暂无好友，尝试搜索或添加。</div>';
        return;
      }
      items.forEach((item) => {
        const btn = document.createElement('button');
        btn.type = 'button';
        btn.className = 'w-full text-left p-3 rounded-lg border border-gray-200 hover:border-primary hover:bg-indigo-50 transition';
        btn.innerHTML = `
          <div class="text-sm font-semibold text-gray-800">${item.remark || item.friendName || item.friendId || '未知好友'}</div>
          <div class="text-xs text-gray-500">${item.friendId || ''}</div>
        `;
        btn.addEventListener('click', () => renderDetail(item));
        listEl.appendChild(btn);
      });
    };

    const renderDetail = (friend) => {
      if (!friend) {
        detailEl.innerHTML = '<div class="text-sm text-gray-500">请选择好友查看详情</div>';
        return;
      }
      detailEl.innerHTML = `
        <div class="space-y-3">
          <div>
            <p class="text-base font-semibold">${friend.remark || friend.friendName || friend.friendId}</p>
            <p class="text-xs text-gray-500">ID：${friend.friendId || '未知'}</p>
          </div>
          <div class="text-sm text-gray-600">状态：${friend.status || '未知'}</div>
          <button class="px-3 py-2 rounded-lg bg-primary text-white text-sm" id="friend-chat-btn">进入会话</button>
        </div>
      `;
      detailEl.querySelector('#friend-chat-btn')?.addEventListener('click', () => {
        if (friend.chatId) {
          chatPage.appendMessage({ content: `打开与 ${friend.remark || friend.friendName || friend.friendId} 的聊天（chatId: ${friend.chatId}）`, timestamp: new Date().toISOString() }, true);
          showSection('chat');
        } else {
          alert('该好友暂未创建会话');
        }
      });
    };

    const loadFriends = async () => {
      try {
        const params = keyword ? { keyword } : {};
        const data = await api.friend.getFriends(params);
        friendsCache = Array.isArray(data) ? data : (data?.content ?? []);
        renderList(friendsCache);
        renderDetail(friendsCache[0]);
      } catch (err) {
        console.error(err);
        listEl.innerHTML = '<div class="p-3 rounded-lg bg-red-50 text-sm text-red-500">加载好友失败</div>';
      }
    };

    let searchTimer = null;
    searchInput?.addEventListener('input', (e) => {
      keyword = e.target.value.trim();
      clearTimeout(searchTimer);
      searchTimer = setTimeout(loadFriends, 300);
    });

    on('friend:update', loadFriends);
    loadFriends();
  }

  function initSearchSection() {
    const input = document.getElementById('global-search');
    const resultEl = document.getElementById('search-result');
    if (!input || !resultEl) return;

    const renderResults = (users = []) => {
      resultEl.innerHTML = '';
      if (!users.length) {
        resultEl.innerHTML = '<div class="p-4 rounded-xl bg-gray-50 text-sm text-gray-500">暂无结果，试试其他关键词</div>';
        return;
      }
      users.forEach((user) => {
        const card = document.createElement('div');
        card.className = 'p-4 rounded-xl border border-gray-200 hover:border-primary hover:shadow transition';
        card.innerHTML = `
          <p class="font-semibold text-gray-800">${user.username || user.userId || '未知用户'}</p>
          <p class="text-xs text-gray-500">ID：${user.userId || '未知'}</p>
        `;
        resultEl.appendChild(card);
      });
    };

    const search = async (keyword) => {
      if (!keyword) {
        renderResults([]);
        return;
      }
      try {
        const data = await api.user.searchUsers(keyword, 0, 12);
        renderResults(Array.isArray(data) ? data : data?.content ?? []);
      } catch (err) {
        console.error(err);
        resultEl.innerHTML = '<div class="p-4 rounded-xl bg-red-50 text-sm text-red-500">搜索失败</div>';
      }
    };

    let debounceTimer = null;
    input.addEventListener('input', (e) => {
      const keyword = e.target.value.trim();
      clearTimeout(debounceTimer);
      debounceTimer = setTimeout(() => search(keyword), 300);
    });
  }

  function initSettingsSection() {
    const profilePanel = document.getElementById('profile-panel');
    const appSettings = document.getElementById('app-settings');
    if (!profilePanel || !appSettings) return;

    const renderProfile = (profile) => {
      profilePanel.innerHTML = `
        <div class="space-y-3">
          <div>
            <label class="text-xs text-gray-500">用户名</label>
            <p class="text-base font-semibold text-gray-800">${profile?.username || '未登录'}</p>
          </div>
          <div>
            <label class="text-xs text-gray-500">邮箱</label>
            <p class="text-sm text-gray-600">${profile?.email || '未设置'}</p>
          </div>
          <div>
            <label class="text-xs text-gray-500">用户ID</label>
            <p class="text-sm text-gray-600">${profile?.userId || '未知'}</p>
          </div>
        </div>
      `;
    };

    const renderAppSettings = () => {
      appSettings.innerHTML = `
        <div class="space-y-3">
          <div>
            <label class="block text-xs text-gray-500 mb-1">服务器地址</label>
            <input type="text" value="${location.origin}" class="w-full px-3 py-2 rounded-lg border border-gray-200" disabled>
          </div>
          <div>
            <label class="block text-xs text-gray-500 mb-1">WebSocket 端点</label>
            <input type="text" value="/ws" class="w-full px-3 py-2 rounded-lg border border-gray-200" disabled>
          </div>
        </div>
      `;
    };

    const loadProfile = async () => {
      try {
        const me = await api.user.me();
        renderProfile(me);
      } catch (err) {
        console.warn('未获取到用户信息', err);
        renderProfile(null);
      }
    };

    renderAppSettings();
    loadProfile();
  }

  function showSection(key) {
    Object.entries(sections).forEach(([name, el]) => {
      if (!el) return;
      el.classList.toggle('hidden', name !== key);
    });
    Object.entries(buttons).forEach(([name, btn]) => {
      if (!btn) return;
      btn.classList.toggle('active', name === key);
    });
    pageTitle && (pageTitle.textContent = key === 'chat' ? '聊天' : key === 'friends' ? '好友' : key === 'search' ? '搜索' : '设置');
  }

  Object.entries(buttons).forEach(([name, btn]) => {
    btn?.addEventListener('click', () => showSection(name));
  });

  function initSidebarAvatar() {
    // Keep logo as the team logo. Only replace the bottom user mini avatar slot.
    const mini = document.querySelector('[data-user-avatar-mini]');
    if (mini) {
      const node = createAvatarIcon({ type: 'user', size: 'mini' });
      mini.replaceWith(node);
    }
  }

  window.addEventListener('DOMContentLoaded', async () => {
    ensureCssLoaded();
    // Wait a tick so the browser applies injected CSS before first render
    await new Promise((r) => setTimeout(r, 0));

    initSidebarAvatar();

    // chat page boot
    chatPage.initDom();
    chatPage.renderDemoChatList();
    await chatPage.connectWs({ api });

    initFriendsSection();
    initSearchSection();
    initSettingsSection();

    showSection('chat');
  });
})();
