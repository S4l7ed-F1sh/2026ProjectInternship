package org.example.connection;

import org.example.dto.notification.PushMessage;

import java.time.LocalDateTime;

public interface ConnectionSession {
    String getUserId();
    String getSessionId();
    LocalDateTime getConnectedAt();
    void send(PushMessage message);
    void close();
}
