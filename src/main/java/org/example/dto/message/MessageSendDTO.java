package org.example.dto.message;

import lombok.Getter;
import lombok.Setter;
import lombok.With;
import org.example.domain.Message;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import java.time.LocalDateTime;
import java.util.Map;

@Getter @Setter
public class MessageSendDTO {
    @NotBlank(message = "MessageSendDTO: must have a sender id!")
    private String senderId;

    @NotBlank(message = "MessageSendDTO: must have a chat id!")
    private String chatId;

    @NotBlank(message = "MessageSendDTO: must have content!")
    @Size(max = 5000, message = "MessageSendDTO: message content too long!")
    private String content;

    @NotNull(message = "MessageSendDTO: must have a message type")
    private Message.MessageType type = Message.MessageType.TEXT;

    private String parentId;

    private boolean isImportant;
    private boolean requireReadReceipt;
    private LocalDateTime scheduledTime;
    private Integer expireAfterSeconds;

    private Map<String, Object> metadata;

    public boolean isScheduledMessage() {
        return scheduledTime != null && scheduledTime.isAfter(LocalDateTime.now());
    }

    private MessageSendDTO(Builder builder) {
        this.senderId = builder.senderId;
        this.chatId = builder.chatId;
        this.content = builder.content;
        this.type = builder.type;
        this.parentId = builder.parentId;
        this.isImportant = builder.isImportant;
        this.requireReadReceipt = builder.requireReadReceipt;
        this.scheduledTime = LocalDateTime.now();
        this.expireAfterSeconds = builder.expireAfterSeconds;
        this.metadata = builder.metadata;
    }

    @With
    public static class Builder {
        private String senderId;
        private String chatId;
        private String content;
        private Message.MessageType type;
        private String parentId = null;
        private boolean isImportant = false;
        private boolean requireReadReceipt = false;
        private Integer expireAfterSeconds = null;
        private Map<String, Object> metadata = null;

        public MessageSendDTO build() {
            return new MessageSendDTO(this);
        }
    }
}