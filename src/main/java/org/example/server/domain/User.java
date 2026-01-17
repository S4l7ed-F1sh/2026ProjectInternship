package org.example.server.domain;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

public class User {
    @Getter
    private final String userId;
    @Getter @Setter
    private String username;
    @Getter @Setter
    private String email;
    @Getter @Setter
    private String phone;
    @Getter @Setter
    private String password;
    @Getter @Setter
    private UserStatus status;
    @Getter
    private final LocalDateTime createdAt;
    @Getter @Setter
    private LocalDateTime lastSeen;
    @Getter @Setter
    private String avatar;
    private Set<String> friendIds;
    private Set<String> chatIds;

    public enum UserStatus {
        ONLINE, OFFLINE
    }

    public User(String userId, String userName, String password, LocalDateTime createdAt) {
        this.userId = userId;
        this.username = userName;
        this.email = "";
        this.phone = "";
        this.password = password;
        this.status = UserStatus.OFFLINE;
        this.createdAt = createdAt;
        this.lastSeen = null;
        this.avatar = "";
        friendIds = new HashSet<String>();
        chatIds = new HashSet<>();
    }

    public Set<String> getFriendIds() { return Collections.unmodifiableSet(friendIds); }
    public Set<String> getChatIds() { return Collections.unmodifiableSet(chatIds); }

    public boolean addFriendId(String friendId) { return this.friendIds.add(friendId); }
    public boolean removeFriendId(String friendId) { return this.friendIds.remove(friendId); }
    public void clearFriendIds() { this.friendIds.clear(); }

    public boolean addChatId(String chatId) { return this.chatIds.add(chatId); }
    public boolean removeChatId(String chatId) { return this.chatIds.remove(chatId); }
    public void clearChatIds() { this.chatIds.clear(); }

    public static class Builder {
        private String userId = "";
        private String userName = "";
        private String password = "";
        private LocalDateTime createdAt = LocalDateTime.now();

        public Builder() { }

        public Builder withUserId(String userId) { this.userId = userId; return this; }
        public Builder withUserName(String userName) { this.userName = userName; return this; }
        public Builder withPassword(String password) { this.password = password; return this; }
        public Builder withCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; return this; }

        public User build() {
            return new User(userId, userName, password, createdAt);
        }
    }
}
