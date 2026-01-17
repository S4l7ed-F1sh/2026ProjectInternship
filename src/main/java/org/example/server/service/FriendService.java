package org.example.server.service;

import org.example.server.domain.Friendship;
import org.example.server.dto.friend.FriendQueryDTO;
import org.example.server.dto.friend.FriendRequestDTO;
import org.example.server.dto.friend.FriendUpdateDTO;

import java.util.List;

public interface FriendService {
    // send a friend request
    Friendship sendFriendRequest(FriendRequestDTO dto);

    // get friend request list
    List<Friendship> getFriendRequests(String userId, Friendship.FriendshipStatus status);

    // accept a friend request
    Friendship acceptFriendRequest(String friendshipId, String userId);
    // reject a friend request
    void rejectFriendRequest(String friendshipId, String userId);

    // get friend list
    List<Friendship> getFriends(FriendQueryDTO dto);

    // get a friendship
    Friendship getFriendship(String userId, String friendId);

    // update a friend's state
    Friendship updateFriend(FriendUpdateDTO dto);

    // delete a friend
    void deleteFriend(String userId, String friendId);

    // block/unblock friend
    Friendship blockUser(String userId, String targetId);
    void unblockUser(String userId, String targetId);

    // search a friend
    List<Friendship> searchFriends(String userId, String keyword);

    // check is or not friend
    boolean isFriend(String userId, String friendId);
}
