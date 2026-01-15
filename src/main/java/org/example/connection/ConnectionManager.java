package org.example.connection;

import org.example.dto.notification.PushMessage;

import java.time.LocalDateTime;

public interface ConnectionManager {
    // user connection management
    void userConnected(String userId, ConnectionSession session);
    void userDisconnected(String userId);
    boolean isUserOnline(String userId);

    // push message
    void pushMessage(String userId, PushMessage message);
    void broadcastToChat(String chatId, PushMessage message, String excludeUserId);

    // session management
    ConnectionSession getSession(String userId);

    void updateHeartbeat(String userId);
}
