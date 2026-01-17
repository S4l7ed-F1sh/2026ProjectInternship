package org.example.server.dto.message;

import lombok.Getter;
import lombok.Setter;

import javax.validation.constraints.NotBlank;

@Getter @Setter
public class MessageDeleteDTO {
    @NotBlank(message = "MessageDeleteDTO: must have a message id!")
    String messageId;

    @NotBlank(message = "MessageDeleteDTO: must have a user id!")
    String userId;

    @NotBlank(message = "MessageDeleteDTO: must have a chat id!")
    String chatId;

    public MessageDeleteDTO() { }
}
