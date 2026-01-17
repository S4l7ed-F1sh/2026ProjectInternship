package org.example.server.dto.chat;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import org.example.server.domain.Chat;

import javax.validation.constraints.NotBlank;

@Builder
@Getter @Setter
public class ChatSettingUpdateDTO {
    @NotBlank(message = "ChatSettingUpdateDTO: must have a operator id!")
    private String operatorId;

    @NotBlank(message = "ChatSettingUpdateDTO: must have a chat id!")
    private String chatId;

    private Chat.ChatSettings settings;
}
