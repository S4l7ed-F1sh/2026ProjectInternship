/**
 * Minimal chat list row button: only shows chat title.
 */
export function createChatListItem({
  title,
  subtitle = '',
  time = '',
  active = false,
  onClick,
  type,
  hasUnread,
} = {}) {
  const btn = document.createElement('button');
  btn.type = 'button';
  btn.className = `ui-chat-item ${active ? 'ui-chat-item-active' : ''}`.trim();

  const chatType = type === 'group' ? 'group' : 'user';
  btn.dataset.chatType = chatType;
  if (hasUnread) btn.dataset.unread = 'true';

  const safeTitle = escapeHtml(title ?? '');
  const safeSubtitle = escapeHtml(subtitle ?? '');
  const safeTime = escapeHtml(time ?? '');
  const subLine = `${safeSubtitle}${safeSubtitle && safeTime ? ' · ' : ''}${safeTime}`;

  const icon = document.createElement('div');
  icon.className = 'ui-chat-avatar';
  icon.setAttribute('data-user-avatar-mini', '');
  icon.dataset.chatType = chatType;
  const img = document.createElement('img');
  img.className = 'ui-chat-avatar-img';
  img.alt = chatType === 'group' ? 'group avatar' : 'user avatar';
  img.src = chatType === 'group' ? '/icons/group_default_icon.png' : '/icons/user_default_icon.png';
  icon.appendChild(img);

  const body = document.createElement('div');
  body.className = 'ui-chat-body';
  body.innerHTML = `
    <div class="ui-chat-title">${safeTitle}</div>
    <div class="ui-chat-sub">${subLine}</div>
  `;

  const meta = document.createElement('div');
  meta.className = 'ui-chat-meta';
  meta.innerHTML = `
    <span class="ui-chat-time">${safeTime}</span>
    <span class="ui-unread-dot${hasUnread ? ' ui-unread-on' : ''}"></span>
  `;

  btn.append(icon, body, meta);

  // Always bind click so it "has reaction" even if onClick is omitted.
  btn.addEventListener('click', (e) => {
    if (typeof onClick === 'function') onClick(e);
  });

  return btn;
}

// Keep createMessageBubble for later use
export function createMessageBubble({ content, sender = '', time = '', outbound = false } = {}) {
  const wrap = document.createElement('div');
  wrap.className = `ui-msg-wrap ${outbound ? 'ui-msg-out' : 'ui-msg-in'}`;
  wrap.innerHTML = `
    <div class="ui-msg-meta">
      <span class="ui-msg-sender">${escapeHtml(sender)}</span>
      <span class="ui-msg-time">${escapeHtml(time)}</span>
    </div>
    <div class="ui-msg-bubble">${escapeHtml(content)}</div>
  `;
  return wrap;
}

function escapeHtml(str = '') {
  return str.replace(/[&<>"]|'/g, (c) => ({
    '&': '&amp;',
    '<': '&lt;',
    '>': '&gt;',
    '"': '&quot;',
    "'": '&#39;',
  }[c]));
}
