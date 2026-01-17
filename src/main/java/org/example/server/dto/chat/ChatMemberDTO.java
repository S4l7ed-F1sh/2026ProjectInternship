package org.example.server.dto.chat;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Builder
@Getter @Setter
public class ChatMemberDTO {
    private String userId;
    private String username;
    private String avatar;
    private String role;           // OWNER/ADMIN/MEMBER
    private LocalDateTime joinedAt;
    private String joinMethod;     // INVITED/INVITE_CODE/SEARCH
    private ChatMemberStatus status;

    // additional info
    private String alias;          // nickname
    private String title;          // title in group
    private LocalDateTime muteUntil;

    public enum ChatMemberStatus {
        ACTIVE, MUTED, BANNED, LEFT
    }
}
