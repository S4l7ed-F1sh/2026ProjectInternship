package org.example.server.service.example;

import org.example.server.domain.User;
import org.example.server.dto.user.PasswordUpdateDTO;
import org.example.server.dto.user.UserProfileUpdateDTO;
import org.example.server.dto.user.UserRegistrationDTO;
import org.example.server.dto.user.UserStatusUpdateDTO;
import org.example.server.service.UserService;
import org.springframework.data.domain.Page;

import java.util.Collection;
import java.util.List;

public class UserServiceExample implements UserService {
    @Override
    public User register(UserRegistrationDTO dto) {
        return null;
    }

    @Override
    public String authenticate(String identifier, String password) {
        return "";
    }

    @Override
    public User getUserById(String userId) {
        return null;
    }

    @Override
    public User getUserByUsername(String username) {
        return null;
    }

    @Override
    public User getUserByEmail(String email) {
        return null;
    }

    @Override
    public User updateProfile(String userId, UserProfileUpdateDTO dto) {
        return null;
    }

    @Override
    public void updateStatus(String userId, UserStatusUpdateDTO dto) {

    }

    @Override
    public void updateLastSeen(String userId) {

    }

    @Override
    public Page<User> searchUsers(String keyword, int page, int size) {
        return null;
    }

    @Override
    public void updatePassword(String userId, PasswordUpdateDTO dto) {

    }

    @Override
    public List<User> getUsersByIds(Collection<String> userIds) {
        return List.of();
    }

    @Override
    public boolean existsById(String userId) {
        return false;
    }

    @Override
    public List<String> getFriendIds(String userId) {
        return List.of();
    }
}
