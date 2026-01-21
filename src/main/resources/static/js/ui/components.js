// UI icon helpers (shared across pages)

const ICON_BASE = '/icons';

export const getDefaultUserAvatar = () => `${ICON_BASE}/user_default_icon.png`;
export const getDefaultGroupAvatar = () => `${ICON_BASE}/group_default_icon.png`;

/**
 * Create an avatar icon component.
 * Size is controlled by CSS presets: ui-icon--mini / ui-icon--medium / ui-icon--large.
 *
 * Returns a wrapper DIV matching the project's slot structure.
 *
 * @param {{ type?:'user'|'group', size?:'mini'|'medium'|'large', onClick?:Function }} opts
 * @returns {HTMLDivElement}
 */
export function createAvatarIcon({ type = 'user', size = 'medium', onClick } = {}) {
  const src = type === 'group' ? getDefaultGroupAvatar() : getDefaultUserAvatar();

  // Wrapper matches main.html slot structure
  const wrap = document.createElement('div');
  wrap.className = 'bg-white w-10 h-10 rounded-lg flex items-center justify-center border border-gray-200 shadow-sm';
  // Keep semantic marker for CSS (mini slot)
  if (size === 'mini') wrap.setAttribute('data-user-avatar-mini', '');

  // Actual clickable button
  const presetClass = size === 'mini' ? 'ui-icon--mini' : size === 'large' ? 'ui-icon--large' : 'ui-icon--medium';
  const btn = document.createElement('button');
  btn.type = 'button';
  btn.className = `ui-icon-btn ${presetClass}`;
  btn.innerHTML = `<img src="${src}" alt="${type} icon" class="ui-icon-img" />`;

  const handler = onClick || (() => { alert(`Icon clicked: ${type}`); });
  btn.addEventListener('click', handler);

  wrap.appendChild(btn);
  return wrap;
}

/**
 * Simple fixed-size icon button (32x32) with click handler.
 * This is a "works first" version to avoid intrinsic 1024x1024 images breaking layouts.
 *
 * @param {{ type?:'user'|'group', onClick?:Function }} opts
 * @returns {HTMLButtonElement}
 */
export function createIconButton32({ type = 'user', onClick } = {}) {
  const src = type === 'group' ? getDefaultGroupAvatar() : getDefaultUserAvatar();
  const btn = document.createElement('button');
  btn.type = 'button';
  btn.className = 'bg-white w-8 h-8 rounded-lg flex items-center justify-center border border-gray-200 shadow-sm';
  btn.innerHTML = `<img src="${src}" alt="${type} icon" style="width:32px;height:32px;object-fit:contain;display:block;" />`;
  btn.addEventListener('click', (e) => {
    e.stopPropagation?.();
    if (onClick) onClick(e);
    else alert(`icon clicked: ${type}`);
  });
  return btn;
}

/**
 * Fixed 32x32 avatar IMG element (NOT a button). Safe to embed inside a chat <button>.
 * Uses object-fit contain so large images (e.g. 1024x1024) never break layout.
 *
 * @param {{ type?:'user'|'group' }} opts
 * @returns {HTMLImageElement}
 */
export function createAvatarImg32({ type = 'user' } = {}) {
  const src = type === 'group' ? getDefaultGroupAvatar() : getDefaultUserAvatar();
  const img = document.createElement('img');
  img.src = src;
  img.alt = `${type} avatar`;
  img.width = 32;
  img.height = 32;
  img.style.width = '32px';
  img.style.height = '32px';
  img.style.objectFit = 'contain';
  img.style.display = 'block';
  return img;
}
