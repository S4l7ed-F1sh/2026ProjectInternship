package org.example.server.service.exampleImpl;

import org.example.server.domain.Friendship;
import org.example.server.dto.friend.FriendQueryDTO;
import org.example.server.dto.friend.FriendRequestDTO;
import org.example.server.dto.friend.FriendUpdateDTO;
import org.example.server.service.FriendService;

import java.util.List;

public class FriendServiceImpl implements FriendService {
    @Override
    public Friendship sendFriendRequest(FriendRequestDTO dto) {
        return null;
    }

    @Override
    public List<Friendship> getFriendRequests(String userId, Friendship.FriendshipStatus status) {
        return List.of();
    }

    @Override
    public Friendship acceptFriendRequest(String friendshipId, String userId) {
        return null;
    }

    @Override
    public void rejectFriendRequest(String friendshipId, String userId) {

    }

    @Override
    public List<Friendship> getFriends(FriendQueryDTO dto) {
        return List.of();
    }

    @Override
    public Friendship getFriendship(String userId, String friendId) {
        return null;
    }

    @Override
    public Friendship updateFriend(FriendUpdateDTO dto) {
        return null;
    }

    @Override
    public void deleteFriend(String userId, String friendId) {

    }

    @Override
    public Friendship blockUser(String userId, String targetId) {
        return null;
    }

    @Override
    public void unblockUser(String userId, String targetId) {

    }

    @Override
    public List<Friendship> searchFriends(String userId, String keyword) {
        return List.of();
    }

    @Override
    public boolean isFriend(String userId, String friendId) {
        return false;
    }
}
