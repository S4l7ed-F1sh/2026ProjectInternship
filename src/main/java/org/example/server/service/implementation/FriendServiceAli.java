package org.example.server.service.aliDatabaseImpl;

import org.example.server.domain.Friendship;
import org.example.server.dto.friend.FriendQueryDTO;
import org.example.server.dto.friend.FriendRequestDTO;
import org.example.server.dto.friend.FriendUpdateDTO;
import org.example.server.repository.FriendshipRepository;
import org.example.server.repository.implementation.FriendshipRepositoryAli;
import org.example.server.service.FriendService;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public class FriendServiceAli implements FriendService {

    private final FriendshipRepository friendshipRepository;

    public FriendServiceAli() {
        this.friendshipRepository = new FriendshipRepositoryAli();
    }

    public FriendServiceAli(FriendshipRepository friendshipRepository) {
        this.friendshipRepository = friendshipRepository;
    }

    @Override
    public Friendship sendFriendRequest(FriendRequestDTO dto) {
        String id = UUID.randomUUID().toString();
        Friendship friendship = Friendship.builder()
                .id(id)
                .userId(dto.getSenderId())
                .friendId(dto.getReceiverId())
                .status(Friendship.FriendshipStatus.PENDING)
                .alias(null)
                .createdAt(LocalDateTime.now())
                .isStarred(false)
                .isMuted(false)
                .build();
        return friendshipRepository.save(friendship);
    }

    @Override
    public List<Friendship> getFriendRequests(String userId, Friendship.FriendshipStatus status) {
        return friendshipRepository.findByUserId(userId, status);
    }

    @Override
    public Friendship acceptFriendRequest(String friendshipId, String userId) {
        Friendship friendship = friendshipRepository.findById(friendshipId).orElseThrow(() -> new RuntimeException("Friendship not found"));
        if (!friendship.getFriendId().equals(userId)) {
            throw new RuntimeException("Not authorized");
        }
        friendship.setStatus(Friendship.FriendshipStatus.ACCEPTED);
        return friendshipRepository.save(friendship);
    }

    @Override
    public void rejectFriendRequest(String friendshipId, String userId) {
        Friendship friendship = friendshipRepository.findById(friendshipId).orElseThrow(() -> new RuntimeException("Friendship not found"));
        if (!friendship.getFriendId().equals(userId)) {
            throw new RuntimeException("Not authorized");
        }
        friendshipRepository.deleteById(friendshipId);
    }

    @Override
    public List<Friendship> getFriends(FriendQueryDTO dto) {
        return friendshipRepository.findByUserId(dto.getUserId(), Friendship.FriendshipStatus.ACCEPTED);
    }

    @Override
    public Friendship getFriendship(String userId, String friendId) {
        return friendshipRepository.findByUserAndFriend(userId, friendId).orElse(null);
    }

    @Override
    public Friendship updateFriend(FriendUpdateDTO dto) {
        Friendship friendship = friendshipRepository.findByUserAndFriend(dto.getUserId(), dto.getFriendId()).orElseThrow(() -> new RuntimeException("Friendship not found"));
        if (dto.getAlias() != null) friendship.setAlias(dto.getAlias());
        friendship.setStarred(dto.isStarred());
        friendship.setMuted(dto.isMuted());
        return friendshipRepository.save(friendship);
    }

    @Override
    public void deleteFriend(String userId, String friendId) {
        Friendship friendship = friendshipRepository.findByUserAndFriend(userId, friendId).orElseThrow(() -> new RuntimeException("Friendship not found"));
        friendshipRepository.deleteById(friendship.getId());
    }

    @Override
    public Friendship blockUser(String userId, String targetId) {
        String id = UUID.randomUUID().toString();
        Friendship friendship = Friendship.builder()
                .id(id)
                .userId(userId)
                .friendId(targetId)
                .status(Friendship.FriendshipStatus.BLOCKED)
                .createdAt(LocalDateTime.now())
                .build();
        return friendshipRepository.save(friendship);
    }

    @Override
    public void unblockUser(String userId, String targetId) {
        Friendship friendship = friendshipRepository.findByUserAndFriend(userId, targetId).orElseThrow(() -> new RuntimeException("Friendship not found"));
        if (friendship.getStatus() == Friendship.FriendshipStatus.BLOCKED) {
            friendshipRepository.deleteById(friendship.getId());
        }
    }

    @Override
    public List<Friendship> searchFriends(String userId, String keyword) {
        // Simplified: return all friends (no search)
        return friendshipRepository.findByUserId(userId, Friendship.FriendshipStatus.ACCEPTED);
    }

    @Override
    public boolean isFriend(String userId, String friendId) {
        Friendship friendship = friendshipRepository.findByUserAndFriend(userId, friendId).orElse(null);
        return friendship != null && friendship.getStatus() == Friendship.FriendshipStatus.ACCEPTED;
    }
}
