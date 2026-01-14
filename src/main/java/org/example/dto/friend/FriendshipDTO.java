package org.example.dto.friend;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import org.example.domain.Friendship;
import org.example.dto.user.UserDTO;

import java.time.LocalDateTime;

@Builder
@Getter @Setter
public class FriendshipDTO {
    private String id;
    private String userId;
    private String friendId;
    private Friendship.FriendshipStatus status;
    private String alias; // 好友备注
    private String category; // 好友分组
    private LocalDateTime createdAt;
    private String greeting;
    private boolean isStarred;
    private boolean isMuted;

    // 好友的详细信息
    private UserDTO friendInfo;

    private FriendshipDTO() {
        this.id = "";
        this.userId = "";
        this.friendId = "";
        this.status = null;
        this.alias = "";
        this.category = "";
        this.createdAt = null;
        this.greeting = "";
        this.isStarred = false;
        this.isMuted = false;
    }

    public static FriendshipDTO fromFriendship(Friendship friendship) {
        FriendshipDTO dto = new FriendshipDTO();
        dto.setId(friendship.getId());
        dto.setUserId(friendship.getUserId());
        dto.setFriendId(friendship.getFriendId());
        dto.setStatus(friendship.getStatus());
        dto.setAlias(friendship.getAlias());
        dto.setCreatedAt(friendship.getCreatedAt());
        dto.setStarred(friendship.isStarred());
        dto.setMuted(friendship.isMuted());
        return dto;
    }
}
