package org.example.server.dto.chat;

import lombok.Getter;
import lombok.Setter;
import org.example.server.domain.Chat;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;

@Getter @Setter
public class ChatUpdateDTO {
    @NotBlank(message = "ChatUpdateDTO: must have a chat id!")
    private String chatId;

    @NotBlank(message = "ChatUpdateDTO: must have a operator id!")
    private String operatorId;

    @Size(min = 1, max = 100, message = "ChatUpdateDTO: illegal name length (1, 100)!")
    private String name;

    private String avatar;
    private String description;
    private Chat.ChatSettings settings;

    // 验证方法
    public boolean hasChanges() {
        return name != null || avatar != null || description != null || settings != null;
    }
}
