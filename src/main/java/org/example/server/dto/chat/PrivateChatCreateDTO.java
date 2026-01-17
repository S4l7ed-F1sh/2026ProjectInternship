package org.example.server.dto.chat;

import lombok.Getter;
import lombok.Setter;

import javax.validation.constraints.NotBlank;

@Getter @Setter
public class PrivateChatCreateDTO extends ChatCreateDTO {
    @NotBlank(message = "PrivateChatCreateDTO: must have a target user id!")
    private String targetUserId;

    // (Optional) initial message
    private String initialMessage;

}
