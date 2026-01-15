package org.example.connection;

import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import org.example.dto.notification.PushMessage;
import org.springframework.web.socket.WebSocketSession;

import java.io.IOException;
import java.time.LocalDateTime;

@Slf4j
public class WebSocketConnectionSession implements ConnectionSession {

    @Getter
    private final WebSocketSession webSocketSession;
    private final LocalDateTime connectedAt;

    public WebSocketConnectionSession(WebSocketSession session) {
        this.webSocketSession = session;
        this.connectedAt = LocalDateTime.now();
    }

    @Override
    public String getUserId() {
        return (String) webSocketSession.getAttributes().get("userId");
    }

    @Override
    public String getSessionId() {
        return webSocketSession.getId();
    }

    @Override
    public LocalDateTime getConnectedAt() {
        return connectedAt;
    }

    @Override
    public void send(PushMessage message) {
        // 这里可以调用WebSocketHandler的sendToUser方法
        // 或者直接使用webSocketSession发送
    }

    @Override
    public void close() {
        try {
            if (webSocketSession.isOpen()) {
                webSocketSession.close();
            }
        } catch (IOException e) {
            log.error("关闭WebSocket连接失败", e);
        }
    }
}