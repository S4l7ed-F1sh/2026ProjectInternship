package org.example.server.repository;

import org.example.server.domain.User;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface UserRepository {
    User save(User user);
    Optional<User> findById(String id);
    Optional<User> findByUsername(String username);
    Optional<User> findByEmail(String email);
    Optional<User> findByPhoneNumber(String phoneNumber);
    List<User> findUsersByIds (Collection<String> userIds);
    boolean existsById(String id);
    boolean existsByUsername(String username);
    void updateUsername(String id, String newUsername);
    void updatePassword(String id, String newPassword);
    void updateStatus(String userId, User.UserStatus status);
    void updateAvatar(String id, String avatar);
    void deleteById(String id);

    boolean addFriend(String userId, String friendId);
    boolean removeFriend(String userId, String friendId);
    List<String> getFriends(String userId);
    boolean addGroup(String groupId, String groupName);
    boolean removeGroup(String groupId, String groupName);
    List<String> getGroups(String userId);
}
