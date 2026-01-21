package org.example.server.controller;

import lombok.extern.slf4j.Slf4j;
import org.example.server.connection.MyWebSocketHandler;
import org.example.server.domain.User;
import org.example.server.dto.common.ApiResponse;
import org.example.server.dto.common.PageResult;
import org.example.server.dto.user.*;
import org.example.server.exception.AuthenticationException;
import org.example.server.service.AuthService;
import org.example.server.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.io.IOException;
import java.util.Collections;
import java.util.List;

@RestController
@RequestMapping("/api/v1/users")
@Validated
@Slf4j
public class UserController {

    private final UserService userService;
    private final AuthService authService;
    private final MyWebSocketHandler wsHandler;

    @Autowired
    public UserController(UserService userService, AuthService authService, MyWebSocketHandler wsHandler) {
        this.userService = userService;
        this.authService = authService;
        this.wsHandler = wsHandler;
    }

    /**
     * 用户注册
     */
    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<UserDTO> register(@Valid @RequestBody UserRegistrationDTO dto) {
        User user = userService.register(dto);
        return ApiResponse.success(UserDTO.fromUser(user), "Successfully registered user");
    }

    /**
     * 用户登录
     */
    @PostMapping("/login")
    public ApiResponse<String> login(@Valid @RequestBody UserLoginDTO dto) {
        String token = authService.login(dto.getIdentifier(), dto.getPassword());
        return ApiResponse.success(token, "Login successful");
    }

    /**
     * 用户注销
     */
    @PostMapping("/logout")
    public ApiResponse<Void> logout(@RequestHeader("Authorization") String token) {
        authService.logout(token);
        return ApiResponse.success(null, "Logout successful");
    }

    /**
     * 获取当前用户信息
     */
    @GetMapping("/me")
    public ApiResponse<UserDTO> getCurrentUser(@RequestHeader("Authorization") String token) {
        String userId = authService.validateToken(token);
        User user = userService.getUserById(userId);
        return ApiResponse.success(UserDTO.fromUser(user));
    }

    /**
     * 获取用户详情
     */
    @GetMapping("/{userId}")
    public ApiResponse<UserDTO> getUser(@PathVariable String userId) {
        User user = userService.getUserById(userId);
        return ApiResponse.success(UserDTO.fromUser(user));
    }

    /**
     * 更新用户资料
     */
    @PutMapping("/{userId}/profile")
    public ApiResponse<UserDTO> updateProfile(@PathVariable String userId,
                                              @Valid @RequestBody UserProfileUpdateDTO dto,
                                              @RequestHeader("Authorization") String token) {
        String currentUserId = authService.validateToken(token);

        if (!currentUserId.equals(userId)) {
            throw AuthenticationException.permissionDenied("Cannot update other user's profile");
        }

        User user = userService.updateProfile(userId, dto);
        notifyFriends(userId, 3); // friends may refresh list/profile
        return ApiResponse.success(UserDTO.fromUser(user), "Successfully updated profile");
    }

    /**
     * 更新用户状态
     */
    @PutMapping("/{userId}/status")
    public ApiResponse<Void> updateStatus(@PathVariable String userId,
                                          @Valid @RequestBody UserStatusUpdateDTO dto,
                                          @RequestHeader("Authorization") String token) {
        String currentUserId = authService.validateToken(token);

        if (!currentUserId.equals(userId)) {
            throw AuthenticationException.permissionDenied("Cannot update other user's status");
        }

        userService.updateStatus(userId, dto);
        notifyFriends(userId, 3);
        return ApiResponse.success(null, "Successfully updated status");
    }

    /**
     * 修改密码
     */
    @PutMapping("/{userId}/password")
    public ApiResponse<Void> updatePassword(@PathVariable String userId,
                                            @Valid @RequestBody PasswordUpdateDTO dto,
                                            @RequestHeader("Authorization") String token) {
        String currentUserId = authService.validateToken(token);

        if (!currentUserId.equals(userId)) {
            throw AuthenticationException.permissionDenied("Cannot update other user's password");
        }

        userService.updatePassword(userId, dto);
        // 密码更新通常无需通知好友，不推送
        return ApiResponse.success(null, "Successfully updated password");
    }

    /**
     * 搜索用户
     */
    @GetMapping("/search")
    public ApiResponse<PageResult<UserDTO>> searchUsers(@RequestParam String keyword,
                                                        @RequestParam(defaultValue = "0") int page,
                                                        @RequestParam(defaultValue = "20") int size) {
        Page<User> users = userService.searchUsers(keyword, page, size);
        List<UserDTO> userDTOs = users.getContent().stream()
                .map(UserDTO::fromUser)
                .toList();
        PageResult<UserDTO> result = new PageResult<>(userDTOs, users.getNumber(), users.getSize(), users.getTotalElements(), users.getTotalPages());
        return ApiResponse.success(result);
    }

    /**
     * 批量获取用户信息
     */
    @GetMapping("/batch")
    public ApiResponse<List<UserDTO>> getUsersByIds(@RequestParam List<String> userIds) {
        List<User> users = userService.getUsersByIds(userIds);
        List<UserDTO> userDTOs = users.stream()
                .map(UserDTO::fromUser)
                .toList();
        return ApiResponse.success(userDTOs);
    }

    /**
     * 检查用户是否存在
     */
    @GetMapping("/{userId}/exists")
    public ApiResponse<Boolean> existsById(@PathVariable String userId) {
        boolean exists = userService.existsById(userId);
        return ApiResponse.success(exists);
    }

    private void notifyFriends(String userId, int code) {
        try {
            List<String> friendIds = userService.getFriendIds(userId);
            for (String fid : friendIds) {
                try {
                    wsHandler.sendCodeToUser(fid, code);
                } catch (IOException ignored) {
                }
            }
        } catch (Exception ignored) {
        }
    }
}
