package org.example.server.domain;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Builder
@Getter
@Setter
public class Message {
    private String messageId;
    private String senderId;
    private String chatId;
    private MessageType type;
    private String content;
    private LocalDateTime timestamp;
    private MessageStatus status;
    private String parentId;

    public enum MessageType {
        TEXT, SYSTEM, NOTIFICATION
    }

    public enum MessageStatus {
        SENT, RECEIVED, READ, FAILED
    }

    public Message(String messageId, String senderId, String chatId, MessageType type, String content, LocalDateTime timestamp, MessageStatus status, String parentId) {
        this.messageId = messageId;
        this.senderId = senderId;
        this.chatId = chatId;
        this.type = type;
        this.content = content;
        this.timestamp = timestamp;
        this.status = status;
        this.parentId = parentId;
    }
}
