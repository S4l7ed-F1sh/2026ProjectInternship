package org.example.dto.friend;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import javax.validation.constraints.NotBlank;
import java.util.Map;

@Builder
@Getter @Setter
public class FriendUpdateDTO {
    @NotBlank(message = "FriendUpdateDTO: must have a user id!")
    private String userId;

    @NotBlank(message = "FriendUpdateDTO: must have a friend id!")
    private String friendId;

    private String alias;
    private String category;
    private Map<String, String> tags; // 好友标签
    private Boolean isStarred; // 是否星标好友
    private Boolean isMuted;   // 是否消息免打扰
}
