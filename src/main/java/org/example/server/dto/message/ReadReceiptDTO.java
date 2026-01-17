package org.example.server.dto.message;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Builder
@Getter @Setter
public class ReadReceiptDTO {
    private String messageId;
    private String userId;
    private String username;
    private String avatar;
    private LocalDateTime readAt;
}