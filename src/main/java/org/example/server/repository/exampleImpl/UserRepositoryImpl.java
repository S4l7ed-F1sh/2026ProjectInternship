package org.example.server.repository.exampleImpl;

import org.example.server.domain.User;
import org.example.server.repository.UserRepository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public class UserRepositoryImpl implements UserRepository {
    @Override
    public User save(User user) {
        return null;
    }

    @Override
    public Optional<User> findById(String id) {
        return Optional.empty();
    }

    @Override
    public Optional<User> findByUsername(String username) {
        return Optional.empty();
    }

    @Override
    public Optional<User> findByEmail(String email) {
        return Optional.empty();
    }

    @Override
    public Optional<User> findByPhoneNumber(String phoneNumber) {
        return Optional.empty();
    }

    @Override
    public List<User> findUsersByIds(Collection<String> userIds) {
        return List.of();
    }

    @Override
    public boolean existsById(String id) {
        return false;
    }

    @Override
    public boolean existsByUsername(String username) {
        return false;
    }

    @Override
    public void updateUsername(String id, String newUsername) {

    }

    @Override
    public void updatePassword(String id, String newPassword) {

    }

    @Override
    public void updateStatus(String userId, User.UserStatus status) {

    }

    @Override
    public void updateAvatar(String id, String avatar) {

    }

    @Override
    public void deleteById(String id) {

    }

    @Override
    public boolean addFriend(String userId, String friendId) {
        return false;
    }

    @Override
    public boolean removeFriend(String userId, String friendId) {
        return false;
    }

    @Override
    public List<String> getFriends(String userId) {
        return List.of();
    }

    @Override
    public boolean addGroup(String groupId, String groupName) {
        return false;
    }

    @Override
    public boolean removeGroup(String groupId, String groupName) {
        return false;
    }

    @Override
    public List<String> getGroups(String userId) {
        return List.of();
    }
}
