package org.example.dto.chat;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import org.example.domain.Chat;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;

@Builder
@Getter @Setter
public abstract class ChatCreateDTO {
    @NotBlank(message = "ChatCreateDTO: must have a create id!")
    private String creatorId;

    @Size(min = 1, max = 100, message = "ChatCreateDTO: illegal name length (1, 100)!")
    private String name;

    private String avatar;
    private String description;
    private Chat.ChatSettings settings;
}
