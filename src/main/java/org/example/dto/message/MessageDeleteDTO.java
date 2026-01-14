package org.example.dto.message;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import javax.validation.constraints.NotBlank;

@Builder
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
