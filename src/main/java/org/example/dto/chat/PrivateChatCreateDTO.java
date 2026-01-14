package org.example.dto.chat;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import org.example.domain.Chat;

import javax.validation.constraints.NotBlank;

@Builder
@Getter @Setter
public class PrivateChatCreateDTO extends ChatCreateDTO {
    @NotBlank(message = "PrivateChatCreateDTO: must have a target user id!")
    private String targetUserId;

    // (Optional) initial message
    private String initialMessage;

}
