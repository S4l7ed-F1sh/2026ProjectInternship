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

    public enum FriendshipStatus {
        PENDING,
        ACCEPTED,
        BLOCKED,
        DELETED,
    }

    public Friendship(String id, String userId, String friendId, FriendshipStatus status, LocalDateTime createdAt, String alias) {
        this.id = id;
        this.userId = userId;
        this.friendId = friendId;
        this.status = status;
        this.createdAt = createdAt;
        this.alias = alias;
    }
}