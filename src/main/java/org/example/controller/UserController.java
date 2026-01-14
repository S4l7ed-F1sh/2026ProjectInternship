package org.example.controller;

import lombok.extern.slf4j.Slf4j;
import org.example.domain.Friendship;
import org.example.domain.User;
import org.example.dto.auth.LoginResultDTO;
import org.example.dto.common.ApiResponse;
import org.example.dto.common.PageResult;
import org.example.dto.friend.FriendQueryDTO;
import org.example.dto.user.*;
import org.example.exception.AuthenticationException;
import org.example.exception.ValidationException;
import org.example.service.AuthService;
import org.example.service.FriendService;
import org.example.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;
import java.util.stream.Collectors;

// controller/UserController.java
@RestController
@RequestMapping("/api/v1/users")
@Validated
@Slf4j
public class UserController {

    private final UserService userService;
    private final FriendService friendService;
    private final AuthService authService;

    @Autowired
    public UserController(UserService userService, FriendService friendService,
                          AuthService authService) {
        this.userService = userService;
        this.friendService = friendService;
        this.authService = authService;
    }

    /**
     * 用户注册
     */
    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<UserDTO> register(@Valid @RequestBody UserRegistrationDTO dto) {
        log.info("User register request: username={}, email={}", dto.getUsername(), dto.getEmail());

        // 验证密码匹配
        if (!dto.isPasswordMatch()) {
            throw ValidationException.invalidParameter("password", "Password does not match");
        }

        User user = userService.register(dto);
        return ApiResponse.success(UserDTO.fromUser(user), "Registered");
    }

    /**
     * 用户登录
     */
    @PostMapping("/login")
    public ApiResponse<LoginResultDTO> login(@Valid @RequestBody UserLoginDTO dto) {
        log.info("User login request: identifier={}", dto.getIdentifier());

        LoginResultDTO result = authService.login(dto);
        return ApiResponse.success(result, "Successfully logged in");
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
    public ApiResponse<UserDTO> getUser(@PathVariable String userId,
                                        @RequestHeader("Authorization") String token) {
        authService.validateToken(token);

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

        // 只能修改自己的资料
        if (!currentUserId.equals(userId)) {
            throw AuthenticationException.permissionDenied("Operator is not user");
        }

        User user = userService.updateProfile(userId, dto);
        return ApiResponse.success(UserDTO.fromUser(user), "Profile updated successfully");
    }

    /**
     * 更新用户状态
     */
    @PutMapping("/{userId}/status")
    public ApiResponse<Void> updateStatus(@PathVariable String userId,
                                          @Valid @RequestBody UserStatusUpdateDTO dto,
                                          @RequestHeader("Authorization") String token) {
        String currentUserId = authService.validateToken(token);

        // 只能修改自己的状态
        if (!currentUserId.equals(userId)) {
            throw AuthenticationException.permissionDenied("Operator is not user");
        }

        userService.updateStatus(userId, dto);
        return ApiResponse.success(null, "Status updated successfully");
    }

    /**
     * 搜索用户
     */
    @GetMapping("/search")
    public ApiResponse<PageResult<UserDTO>> searchUsers(
            @RequestParam String keyword,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestHeader("Authorization") String token) {

        authService.validateToken(token);

        Page<User> users = userService.searchUsers(keyword, page, size);
        List<UserDTO> userDTOs = users.getContent().stream()
                .map(UserDTO::fromUser)
                .collect(Collectors.toList());

        PageResult<UserDTO> result = new PageResult<>(
                userDTOs, page, size, users.getTotalElements(), users.getTotalPages()
        );

        return ApiResponse.success(result);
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
            throw AuthenticationException.permissionDenied("Operator is not user");
        }

        if (!dto.isPasswordMatch()) {
            throw ValidationException.invalidParameter("confirmPassword", "Password does not match");
        }

        userService.updatePassword(userId, dto);
        return ApiResponse.success(null, "Password updated successfully");
    }

    /**
     * 登出
     */
    @PostMapping("/logout")
    public ApiResponse<Void> logout(@RequestHeader("Authorization") String token) {
        authService.logout(token);
        return ApiResponse.success(null, "Successfully logged out");
    }

    /**
     * 获取用户的好友列表
     */
    @GetMapping("/{userId}/friends")
    public ApiResponse<List<UserDTO>> getFriends(@PathVariable String userId,
                                                 @RequestHeader("Authorization") String token) {
        String currentUserId = authService.validateToken(token);

        if (!currentUserId.equals(userId)) {
            throw AuthenticationException.permissionDenied("Operator is not user");
        }

        FriendQueryDTO dto = new FriendQueryDTO();
        dto.setUserId(userId);

        List<Friendship> friendships = friendService.getFriends(dto);

        List<User> friends = userService.getUsersByIds(friendships.stream()
                .map(Friendship::getUserId)
                .collect(Collectors.toList()));
        List<UserDTO> friendDTOs = friends.stream()
                .map(UserDTO::fromUser)
                .collect(Collectors.toList());

        return ApiResponse.success(friendDTOs);
    }
}
