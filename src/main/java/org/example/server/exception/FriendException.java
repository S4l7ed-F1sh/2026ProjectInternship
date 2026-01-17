package org.example.server.exception;

/**
 * 好友关系相关异常
 */
public class FriendException extends BaseException {
    public FriendException(String code, String message) {
        super(code, message, 400);
    }

    // 常用静态工厂方法
    public static FriendException alreadyFriends(String userId, String friendId) {
        FriendException ex = new FriendException("ALREADY_FRIENDS",
                String.format("Already Friends: userId=%s, friendId=%s", userId, friendId));
        ex.addDetail("userId", userId);
        ex.addDetail("friendId", friendId);
        return ex;
    }

    public static FriendException requestNotFound(String requestId) {
        FriendException ex = new FriendException("FRIEND_REQUEST_NOT_FOUND",
                String.format("Friend Request Not Found: %s", requestId));
        ex.addDetail("requestId", requestId);
        return ex;
    }

    public static FriendException cannotAddSelf() {
        return new FriendException("CANNOT_ADD_SELF", "Cannot Add Self");
    }

    public static FriendException blocked(String userId, String targetId) {
        FriendException ex = new FriendException("USER_BLOCKED",
                String.format("User Blocked: userId=%s, targetId=%s", userId, targetId));
        ex.addDetail("userId", userId);
        ex.addDetail("targetId", targetId);
        return ex;
    }
}
