package org.example.dto.chat;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import javax.validation.constraints.NotBlank;
import java.time.LocalDateTime;

@Builder
@Getter @Setter
public class ChatMemberUpdateDTO {
    @NotBlank(message = "ChatMemberUpdateDTO: must have a chat id!")
    private String chatId;

    @NotBlank(message = "ChatMemberUpdateDTO: must have a operator id!")
    private String operatorId;

    @NotBlank(message = "ChatMemberUpdateDTO: must have a target user id!")
    private String targetUserId;

    private String role;
    private String alias;
    private String title;
    private ChatMemberDTO.ChatMemberStatus status;
    private LocalDateTime muteUntil;
    private String reason; // reason (if the member is kicked, etc.)

    public ChatMemberUpdateDTO() {}
}
