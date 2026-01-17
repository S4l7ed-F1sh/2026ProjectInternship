package org.example.server.dto.user;

import lombok.Getter;
import lombok.Setter;
import org.example.server.domain.User;

import java.time.LocalDateTime;

@Getter @Setter
public class UserDTO {
    private String userId;
    private String username;
    private String email;
    private String phone;
    private String avatar;
    private String password;
    private User.UserStatus status;
    private LocalDateTime createdAt;
    private LocalDateTime lastSeen;
    private int friendCount;
    private int chatCount;

    public static UserDTO fromUser(User user) {
        UserDTO dto = new UserDTO();
        dto.setUserId(user.getUserId());
        dto.setUsername(user.getUsername());
        dto.setEmail(user.getEmail());
        dto.setPhone(user.getPhone());
        dto.setAvatar(user.getAvatar());
        dto.setPassword(user.getPassword());
        dto.setStatus(user.getStatus());
        dto.setCreatedAt(user.getCreatedAt());
        dto.setLastSeen(user.getLastSeen());
        dto.setFriendCount(user.getFriendIds() != null ? user.getFriendIds().size() : 0);
        dto.setChatCount(user.getChatIds() != null ? user.getChatIds().size() : 0);
        return dto;
    }
}
