package org.example.dto.connection;

import lombok.Getter;
import lombok.Setter;

import javax.validation.constraints.NotBlank;
import java.time.LocalDateTime;

@Getter @Setter
public class ReadReceiptMessage {
    @NotBlank
    private String userId;

    @NotBlank
    private String messageId;

    @NotBlank
    private String chatId;

    private LocalDateTime readAt;
}
