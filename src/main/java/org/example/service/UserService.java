package org.example.service;

import org.example.domain.User;
import org.example.dto.user.UserRegistrationDTO;

import java.util.List;

public interface UserService {
    User register(UserRegistrationDTO dto);
    User updateProfile(String userId, UserProfileUpdateDTO dto);
    void updateStatus(String userId, User.UserStatus status);
    List<User> searchUsers(String keyword);
}