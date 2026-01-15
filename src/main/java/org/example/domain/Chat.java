package org.example.domain;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import lombok.With;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

@Builder
public class Chat {
    @Getter
    private final String chatId;
    @Getter
    private final ChatType type;
    @Getter @Setter
    private String name;
    @Getter @Setter
    private String avatar;
    @Getter
    private final String creatorId; // 我决定这个软件没有转让、管理员等功能，不然太麻烦了
    @Getter @Setter
    private LocalDateTime createdAt;
    private Set<String> memberIds;
    @Getter @Setter
    private ChatSettings settings;
    @Getter @Setter
    private String lastMessageId;

    @Getter
    public static class ChatSettings {
        private final int maximumMembers;
        private final int maximumAdmins;
        private final boolean muteNotifications;
        private final boolean allowAddMembers;

        private ChatSettings(int maximumMembers, int maximumAdmins, boolean muteNotifications, boolean allowAddMembers) {
            this.maximumMembers = maximumMembers;
            this.maximumAdmins = maximumAdmins;
            this.muteNotifications = muteNotifications;
            this.allowAddMembers = allowAddMembers;
        }

        public static class Builder {
            private int maximumMembers = 10;
            private int maximumAdmins = 2;
            private boolean muteNotifications = false;
            private boolean allowAddMembers = true;

            public Builder() { }

            public Builder withMaximumMembers(int maximumMembers) { this.maximumMembers = maximumMembers; return this; }
            public Builder withMaximumAdmins(int maximumAdmins) { this.maximumAdmins = maximumAdmins; return this; }
            public Builder withMuteNotifications(boolean muteNotifications) { this.muteNotifications = muteNotifications; return this; }
            public Builder withAllowAddMembers(boolean allowAddMembers) { this.allowAddMembers = allowAddMembers; return this; }

            public ChatSettings build() {
                return new ChatSettings(maximumMembers, maximumAdmins, muteNotifications, allowAddMembers);
            }
        }

    }

    public enum ChatType {
        PRIVATE, GROUP
    }

    public Chat(String chatId, ChatType type, String name, String avatar, String creatorId, ChatSettings settings) {
        this.chatId = chatId;
        this.type = type;
        this.name = name;
        this.avatar = avatar;
        this.creatorId = creatorId;
        this.memberIds = new HashSet<>();
        this.settings = settings;
        this.lastMessageId = "";
    }

    public Set<String> getMemberIds() { return Collections.unmodifiableSet(memberIds); }

    public boolean addMemberId(String memberId) { return this.memberIds.add(memberId); }
    public boolean removeMemberId(String memberId) { return this.memberIds.remove(memberId); }
    public void clearMemberIds() { this.memberIds.clear(); }
}
