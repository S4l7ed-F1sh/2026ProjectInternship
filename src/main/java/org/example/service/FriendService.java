package org.example.service;

import org.example.domain.Friendship;
import org.example.domain.User;

import java.util.List;

public interface FriendService {
    Friendship sendFriendRequest(String senderId, String receiverId);
    void acceptFriendRequest(String friendshipId);
    void rejectFriendRequest(String friendshipId);
    void blockUser(String userId, String targetId);
    void unblockUser(String userId, String targetId);
    List<Friendship> getFriendRequests(String userId);
    List<User> getFriends(String userId);
}
