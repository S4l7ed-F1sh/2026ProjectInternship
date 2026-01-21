// 极简事件总线：on/emit/off，新增 emitAsync 便于等待异步处理
const listeners = new Map();

export function on(event, handler) {
  if (!listeners.has(event)) listeners.set(event, new Set());
  listeners.get(event).add(handler);
  return () => off(event, handler);
}

export function off(event, handler) {
  listeners.get(event)?.delete(handler);
}

export function emit(event, payload) {
  listeners.get(event)?.forEach((fn) => {
    try { fn(payload); } catch (e) { console.error(e); }
  });
}

export async function emitAsync(event, payload) {
  const fns = listeners.get(event);
  if (!fns) return;
  for (const fn of fns) {
    try { await fn(payload); } catch (e) { console.error(e); }
  }
}
