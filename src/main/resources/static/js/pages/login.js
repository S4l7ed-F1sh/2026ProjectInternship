import '../core/config.js';
import { api, setToken } from '../core/apiClient.js';

// Dynamically ensure shared styles are loaded (works with relative file paths)
function ensureCssLoaded() {
  const ensure = (href) => {
    if (document.querySelector(`link[data-dyn-css="${href}"]`)) return;
    const link = document.createElement('link');
    link.rel = 'stylesheet';
    link.href = href;
    link.setAttribute('data-dyn-css', href);
    document.head.appendChild(link);
  };
  ensure('./css/ui-components.css');
  ensure('./css/chat-components.css');
}

(() => {
  ensureCssLoaded();

  const loginTab = document.getElementById('login-tab');
  const registerTab = document.getElementById('register-tab');
  const loginForm = document.getElementById('login-form');
  const registerForm = document.getElementById('register-form');

  function activateLogin() {
    loginForm?.classList.remove('hidden');
    registerForm?.classList.add('hidden');
  }

  function activateRegister() {
    registerForm?.classList.remove('hidden');
    loginForm?.classList.add('hidden');
  }

  loginTab?.addEventListener('click', activateLogin);
  registerTab?.addEventListener('click', activateRegister);

  loginForm?.addEventListener('submit', async (e) => {
    e.preventDefault();
    const identifier = document.getElementById('login-identifier')?.value || '';
    const password = document.getElementById('login-password')?.value || '';
    try {
      const res = await api.login(identifier, password);
      if (res?.data) setToken(res.data);
      window.location.href = '/main.html';
    } catch (err) {
      alert('登录失败：' + err.message);
    }
  });

  registerForm?.addEventListener('submit', async (e) => {
    e.preventDefault();
    const payload = {
      username: document.getElementById('register-username')?.value || '',
      password: document.getElementById('register-password')?.value || '',
      email: document.getElementById('register-email')?.value || undefined,
      phone: document.getElementById('register-phone')?.value || undefined,
    };
    try {
      const res = await api.register(payload);
      if (res?.data?.token) setToken(res.data.token);
      window.location.href = '/main.html';
    } catch (err) {
      alert('注册失败：' + err.message);
    }
  });

  activateLogin();
})();
