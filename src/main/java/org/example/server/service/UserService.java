package org.example.server.service;

import org.example.server.domain.User;
import org.example.server.dto.user.PasswordUpdateDTO;
import org.example.server.dto.user.UserProfileUpdateDTO;
import org.example.server.dto.user.UserRegistrationDTO;
import org.example.server.dto.user.UserStatusUpdateDTO;
import org.springframework.data.domain.Page;

import java.util.Collection;
import java.util.List;

public interface UserService {

    /**
     * 用户注册
     */
    User register(UserRegistrationDTO dto);

    /**
     * 用户认证
     */
    String authenticate(String identifier, String password);

    /**
     * 根据ID获取用户
     */
    User getUserById(String userId);

    /**
     * 根据用户名获取用户
     */
    User getUserByUsername(String username);

    /**
     * 根据邮箱获取用户
     */
    User getUserByEmail(String email);

    /**
     * 更新用户资料
     */
    User updateProfile(String userId, UserProfileUpdateDTO dto);

    /**
     * 更新用户状态
     */
    void updateStatus(String userId, UserStatusUpdateDTO dto);

    /**
     * 更新用户最后在线时间
     */
    void updateLastSeen(String userId);

    /**
     * 搜索用户
     */
    Page<User> searchUsers(String keyword, int page, int size);

    /**
     * 修改密码
     */
    void updatePassword(String userId, PasswordUpdateDTO dto);

    /**
     * 批量获取用户信息
     */
    List<User> getUsersByIds(Collection<String> userIds);

    /**
     * 检查用户是否存在
     */
    boolean existsById(String userId);

    /**
     * 获取用户的好友ID列表
     */
    List<String> getFriendIds(String userId);
}