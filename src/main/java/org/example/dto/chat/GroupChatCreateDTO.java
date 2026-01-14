package org.example.dto.chat;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.Size;
import java.util.List;
import java.util.Map;

@Builder
@Getter @Setter
public class GroupChatCreateDTO extends ChatCreateDTO {
    @NotEmpty(message = "GroupChatCreateDTO: member ids can't be empty!")
    @Size(min = 2, max = 500, message = "GroupChatCreateDTO: illegal member id length (2, 500)!")
    private List<String> memberIds;

    private boolean isPublic;
    private String inviteCode;
    private String joinPermission;     // ANYONE/INVITE_ONLY/APPROVAL_REQUIRED
    private List<String> adminIds;
    private Map<String, String> tags;

    // verification
    public boolean hasValidMemberCount() {
        return memberIds != null && memberIds.size() >= 2 && memberIds.size() <= 500;
    }
}
