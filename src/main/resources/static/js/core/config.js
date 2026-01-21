// 全局配置：可在 window.APP_CONFIG 覆盖 apiBase/wsBase
(function (w) {
  const defaultApiBase = `${location.protocol}//${location.host}/api/v1`;
  const wsScheme = location.protocol === 'https:' ? 'wss:' : 'ws:';
  const defaultWsBase = `${wsScheme}//${location.host}/ws`;
  const defaults = { apiBase: defaultApiBase, wsBase: defaultWsBase };
  w.AppConfig = Object.assign({}, defaults, w.APP_CONFIG || {});
})(window);

export const AppConfig = window.AppConfig;

