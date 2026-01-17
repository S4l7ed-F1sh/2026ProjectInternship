package org.example.server.dto.message;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter @Setter
public class MessageReferenceDTO {
    private String messageId;
    private String senderId;
    private String senderName;
    private String content;
    private LocalDateTime timestamp;
}
