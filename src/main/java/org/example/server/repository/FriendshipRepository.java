package org.example.server.repository;

import org.example.server.domain.Friendship;

import java.util.List;
import java.util.Optional;

public interface FriendshipRepository {
    Friendship save(Friendship friendship);
    Optional<Friendship> findById(String id);
    Optional<Friendship> findByUserAndFriend(String userId, String friendId);
    List<Friendship> findByUserId(String userId, Friendship.FriendshipStatus status);
    void updateStatus(String id, Friendship.FriendshipStatus status);
    void deleteById(String id);
}
