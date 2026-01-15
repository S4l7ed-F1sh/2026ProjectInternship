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
        this.metadata = null;
    }

    public static class Builder {
        private String senderId;
        private String chatId;
        private String content;
        private Message.MessageType type;
        private String parentId = null;
        private boolean isImportant = false;
        private boolean requireReadReceipt = false;
        private Integer expireAfterSeconds = null;

        public Builder withSenderId( String senderId) { this.senderId = senderId; return this; }
        public Builder withChatId( String chatId) { this.chatId = chatId; return this; }
        public Builder withContent( String content) { this.content = content; return this; }
        public Builder withType( Message.MessageType type ) { this.type = type; return this; }
        public Builder withParentId( String parentId) { this.parentId = parentId; return this; }
        public Builder withIsImportant(boolean isImportant) { this.isImportant = isImportant; return this; }
        public Builder withRequireReadReceipt(boolean requireReadReceipt) { this.requireReadReceipt = requireReadReceipt; return this; }
        public Builder withExpireAfterSeconds(Integer expireAfterSeconds) { this.expireAfterSeconds = expireAfterSeconds; return this; }

        public MessageSendDTO build() {
            return new MessageSendDTO(this);
        }
    }
}