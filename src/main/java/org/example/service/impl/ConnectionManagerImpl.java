package org.example.service.impl;

import lombok.extern.slf4j.Slf4j;
import org.example.connection.ConnectionManager;
import org.example.connection.ConnectionSession;
import org.example.dto.notification.PushMessage;
import org.example.dto.websocket.WebSocketMessage;
import org.example.handler.WebSocketHandler;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

@Service
@Slf4j
public class ConnectionManagerImpl implements ConnectionManager {

    // 用户ID -> 连接会话
    private final ConcurrentMap<String, ConnectionSession> userSessions = new ConcurrentHashMap<>();
    // 用户ID -> 最后心跳时间
    private final ConcurrentMap<String, Long> lastHeartbeat = new ConcurrentHashMap<>();

    @Autowired
    private WebSocketHandler webSocketHandler;

    @Override
    public void userConnected(String userId, ConnectionSession session) {
        userSessions.put(userId, session);
        lastHeartbeat.put(userId, System.currentTimeMillis());
        log.info("用户连接: userId={}, sessionId={}", userId, session.getSessionId());

        // 可以发送离线期间的消息
        deliverOfflineMessages(userId);
    }

    @Override
    public void userDisconnected(String userId) {
        ConnectionSession session = userSessions.remove(userId);
        lastHeartbeat.remove(userId);

        if (session != null) {
            log.info("用户断开连接: userId={}, sessionId={}", userId, session.getSessionId());
        }
    }

    @Override
    public boolean isUserOnline(String userId) {
        return userSessions.containsKey(userId);
    }

    @Override
    public void pushMessage(String userId, PushMessage pushMessage) {
        ConnectionSession session = userSessions.get(userId);
        if (session == null) {
            log.debug("用户不在线，无法推送消息: userId={}", userId);
            // 可以存入离线消息队列
            storeOfflineMessage(userId, pushMessage);
            return;
        }

        try {
            // 转换为WebSocket消息
            WebSocketMessage wsMessage = convertToWebSocketMessage(pushMessage);

            // 通过WebSocketHandler发送
            webSocketHandler.sendToUser(userId, wsMessage);

        } catch (Exception e) {
            log.error("推送消息失败: userId={}", userId, e);
        }
    }

    @Override
    public void broadcastToChat(String chatId, PushMessage message, String excludeUserId) {
        // 获取聊天的所有成员（需要ChatService）
        // 遍历成员，为每个在线成员推送消息（排除excludeUserId）
    }

    @Override
    public void updateHeartbeat(String userId) {
        lastHeartbeat.put(userId, System.currentTimeMillis());
    }

    @Override
    public ConnectionSession getSession(String userId) {
        return userSessions.get(userId);
    }

    private WebSocketMessage convertToWebSocketMessage(PushMessage pushMessage) {
        WebSocketMessage wsMessage = new WebSocketMessage();
        wsMessage.setType("PUSH_MESSAGE");
        wsMessage.setData(new HashMap<>());
        wsMessage.getData().put("pushMessage", pushMessage);
        return wsMessage;
    }

    private void deliverOfflineMessages(String userId) {
        // 获取用户的离线消息并发送
        // 实现取决于你的离线消息存储方式
    }

    private void storeOfflineMessage(String userId, PushMessage message) {
        // 存储离线消息
        // 实现取决于你的离线消息存储方式
    }
}