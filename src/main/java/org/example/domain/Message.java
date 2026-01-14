package org.example.domain;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Builder
@Getter
public class Message {
    private final String messageId;
    private final String senderId;
    private final String chatId;
    private final MessageType type;
    private final String content;
    private final LocalDateTime timestamp;
    @Setter
    private MessageStatus status;
    private final String parentId;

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
