package org.example.domain;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Builder
@Getter
public class Friendship {
    private final String id;
    private final String userId;
    private final String friendId;
    @Setter
    private FriendshipStatus status;
    private final LocalDateTime createdAt;
    @Setter
    private String alias;
    @Setter
    private boolean isStarred;
    @Setter
    private boolean isMuted;

    public enum FriendshipStatus {
        PENDING,
        ACCEPTED,
        BLOCKED,
        DELETED,
    }
}