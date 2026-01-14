package org.example.dto.connection;

import lombok.Getter;
import lombok.Setter;

import javax.validation.constraints.NotBlank;

@Getter @Setter
public class TypingMessage {
    @NotBlank
    private String userId;

    @NotBlank
    private String chatId;

    private boolean isTyping;
    private String composition;
}
