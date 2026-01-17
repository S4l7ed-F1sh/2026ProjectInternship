package org.example.server.repository.exampleImpl;

import org.example.server.domain.Friendship;
import org.example.server.repository.FriendshipRepository;

import java.util.List;
import java.util.Optional;

public class FriendshipRepositoryImpl implements FriendshipRepository {
    @Override
    public Friendship save(Friendship friendship) {
        return null;
    }

    @Override
    public Optional<Friendship> findById(String id) {
        return Optional.empty();
    }

    @Override
    public Optional<Friendship> findByUserAndFriend(String userId, String friendId) {
        return Optional.empty();
    }

    @Override
    public List<Friendship> findByUserId(String userId, Friendship.FriendshipStatus status) {
        return List.of();
    }

    @Override
    public void updateStatus(String id, Friendship.FriendshipStatus status) {

    }

    @Override
    public void deleteById(String id) {

    }
}
