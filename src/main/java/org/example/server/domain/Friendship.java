package org.example.server.domain;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Builder
@Getter
@Setter
public class Friendship {
    private String id;
    private String userId;
    private String friendId;
    private FriendshipStatus status;
    private LocalDateTime createdAt;
    private String alias;
    private boolean isStarred;
    private boolean isMuted;

    public enum FriendshipStatus {
        PENDING,
        ACCEPTED,
        BLOCKED,
        DELETED,
    }
}