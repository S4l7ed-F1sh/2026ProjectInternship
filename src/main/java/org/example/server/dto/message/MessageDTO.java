package org.example.server.dto.message;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import org.example.server.domain.Message;

import java.time.LocalDateTime;

@Builder
@Getter @Setter
public class MessageDTO {
    private String messageId;
    private String senderId;
    private String chatId;
    private Message.MessageType type;
    private String content;
    private LocalDateTime timestamp;
    private Message.MessageStatus status;
    private String parentId;

    public static MessageDTO fromMessage(Message message) {
        return MessageDTO.builder()
                .messageId(message.getMessageId())
                .senderId(message.getSenderId())
                .chatId(message.getChatId())
                .type(message.getType())
                .content(message.getContent())
                .timestamp(message.getTimestamp())
                .status(message.getStatus())
                .parentId(message.getParentId())
                .build();
    }

    public String getMessageId() {
        return messageId;
    }

    public String getSenderId() {
        return senderId;
    }

    public String getChatId() {
        return chatId;
    }

    public Message.MessageType getType() {
        return type;
    }

    public String getContent() {
        return content;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public Message.MessageStatus getStatus() {
        return status;
    }

    public String getParentId() {
        return parentId;
    }
}
