package org.example.server.service.aliDatabaseImpl;

import org.example.server.domain.User;
import org.example.server.dto.user.PasswordUpdateDTO;
import org.example.server.dto.user.UserProfileUpdateDTO;
import org.example.server.dto.user.UserRegistrationDTO;
import org.example.server.dto.user.UserStatusUpdateDTO;
import org.example.server.repository.UserRepository;
import org.example.server.repository.implementation.UserRepositoryAli;
import org.example.server.service.UserService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;
import java.util.UUID;

public class UserServiceAli implements UserService {

    private final UserRepository userRepository;

    public UserServiceAli() {
        this.userRepository = new UserRepositoryAli();
    }

    public UserServiceAli(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public User register(UserRegistrationDTO dto) {
        String userId = UUID.randomUUID().toString();
        User user = new User(userId, dto.getUsername(), dto.getPassword(), LocalDateTime.now());
        user.setEmail(dto.getEmail());
        user.setPhone(dto.getPhone());
        user.setStatus(User.UserStatus.ONLINE);
        return userRepository.save(user);
    }

    @Override
    public User getUserById(String userId) {
        return userRepository.findById(userId).orElseThrow(() -> new RuntimeException("User not found"));
    }

    @Override
    public User getUserByUsername(String username) {
        return userRepository.findByUsername(username).orElseThrow(() -> new RuntimeException("User not found"));
    }

    @Override
    public User getUserByEmail(String email) {
        return userRepository.findByEmail(email).orElseThrow(() -> new RuntimeException("User not found"));
    }

    @Override
    public User updateProfile(String userId, UserProfileUpdateDTO dto) {
        User user = getUserById(userId);
        if (dto.getUsername() != null) user.setUsername(dto.getUsername());
        if (dto.getEmail() != null) user.setEmail(dto.getEmail());
        if (dto.getPhone() != null) user.setPhone(dto.getPhone());
        if (dto.getAvatar() != null) user.setAvatar(dto.getAvatar());
        return userRepository.save(user);
    }

    @Override
    public void updateStatus(String userId, UserStatusUpdateDTO dto) {
        userRepository.updateStatus(userId, dto.getStatus());
    }

    @Override
    public void updateLastSeen(String userId) {
        User user = getUserById(userId);
        user.setLastSeen(LocalDateTime.now());
        userRepository.save(user);
    }

    @Override
    public Page<User> searchUsers(String keyword, int page, int size) {
        // Simplified: return empty page
        return new PageImpl<>(List.of(), PageRequest.of(page, size), 0);
    }

    @Override
    public void updatePassword(String userId, PasswordUpdateDTO dto) {
        userRepository.updatePassword(userId, dto.getNewPassword());
    }

    @Override
    public List<User> getUsersByIds(Collection<String> userIds) {
        return userRepository.findUsersByIds(userIds);
    }

    @Override
    public boolean existsById(String userId) {
        return userRepository.existsById(userId);
    }
}
