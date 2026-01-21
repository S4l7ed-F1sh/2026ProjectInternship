package org.example.server.controller;

import lombok.extern.slf4j.Slf4j;
import org.example.server.connection.MyWebSocketHandler;
import org.example.server.domain.Friendship;
import org.example.server.dto.common.ApiResponse;
import org.example.server.dto.friend.*;
import org.example.server.exception.AuthenticationException;
import org.example.server.service.AuthService;
import org.example.server.service.FriendService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.io.IOException;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/v1/friends")
@Validated
@Slf4j
public class FriendController {

    private final FriendService friendService;
    private final AuthService authService;
    private final MyWebSocketHandler wsHandler;

    @Autowired
    public FriendController(FriendService friendService, AuthService authService, MyWebSocketHandler wsHandler) {
        this.friendService = friendService;
        this.authService = authService;
        this.wsHandler = wsHandler;
    }

    /**
     * 发送好友请求
     */
    @PostMapping("/request")
    public ApiResponse<FriendshipDTO> sendFriendRequest(@Valid @RequestBody FriendRequestDTO dto,
                                                        @RequestHeader("Authorization") String token) {
        String userId = authService.validateToken(token);

        if (!userId.equals(dto.getSenderId())) {
            throw AuthenticationException.permissionDenied("Operator is not user");
        }

        Friendship friendship = friendService.sendFriendRequest(dto);
        notifyUser(dto.getReceiverId(), 4); // friend requests changed
        return ApiResponse.success(FriendshipDTO.fromFriendship(friendship), "Successfully sent friend request");
    }

    /**
     * 获取好友请求列表
     */
    @GetMapping("/requests")
    public ApiResponse<List<FriendshipDTO>> getFriendRequests(@RequestParam Friendship.FriendshipStatus status,
                                                              @RequestHeader("Authorization") String token) {
        String userId = authService.validateToken(token);

        List<Friendship> requests = friendService.getFriendRequests(userId, status);
        List<FriendshipDTO> dtos = requests.stream()
                .map(FriendshipDTO::fromFriendship)
                .collect(Collectors.toList());
        return ApiResponse.success(dtos);
    }

    /**
     * 接受好友请求
     */
    @PostMapping("/accept/{friendshipId}")
    public ApiResponse<FriendshipDTO> acceptFriendRequest(@PathVariable String friendshipId,
                                                          @RequestHeader("Authorization") String token) {
        String userId = authService.validateToken(token);

        Friendship friendship = friendService.acceptFriendRequest(friendshipId, userId);
        notifyUser(friendship.getUserId(), 3); // friend list changed for requester
        notifyUser(friendship.getFriendId(), 3); // friend list changed for acceptor
        return ApiResponse.success(FriendshipDTO.fromFriendship(friendship), "Successfully accepted friend request");
    }

    /**
     * 拒绝好友请求
     */
    @PostMapping("/reject/{friendshipId}")
    public ApiResponse<Void> rejectFriendRequest(@PathVariable String friendshipId,
                                                 @RequestHeader("Authorization") String token) {
        String userId = authService.validateToken(token);

        friendService.rejectFriendRequest(friendshipId, userId);
        notifyUser(userId, 4); // request list refreshed
        return ApiResponse.success(null, "Successfully rejected friend request");
    }

    /**
     * 获取好友列表
     */
    @GetMapping
    public ApiResponse<List<FriendshipDTO>> getFriends(@Valid FriendQueryDTO dto,
                                                       @RequestHeader("Authorization") String token) {
        String userId = authService.validateToken(token);

        if (!userId.equals(dto.getUserId())) {
            throw AuthenticationException.permissionDenied("Cannot access other user's friends");
        }

        List<Friendship> friends = friendService.getFriends(dto);
        List<FriendshipDTO> dtos = friends.stream()
                .map(FriendshipDTO::fromFriendship)
                .collect(Collectors.toList());
        return ApiResponse.success(dtos);
    }

    /**
     * 获取好友关系详情
     */
    @GetMapping("/relationship")
    public ApiResponse<FriendshipDTO> getFriendship(@RequestParam String userId,
                                                    @RequestParam String friendId,
                                                    @RequestHeader("Authorization") String token) {
        String currentUserId = authService.validateToken(token);

        if (!currentUserId.equals(userId)) {
            throw AuthenticationException.permissionDenied("Cannot access other user's relationships");
        }

        Friendship friendship = friendService.getFriendship(userId, friendId);
        return ApiResponse.success(FriendshipDTO.fromFriendship(friendship));
    }

    /**
     * 更新好友信息
     */
    @PutMapping("/{friendId}")
    public ApiResponse<FriendshipDTO> updateFriend(@PathVariable String friendId,
                                                   @Valid @RequestBody FriendUpdateDTO dto,
                                                   @RequestHeader("Authorization") String token) {
        String userId = authService.validateToken(token);

        if (!userId.equals(dto.getUserId())) {
            throw AuthenticationException.permissionDenied("Operator is not user");
        }

        Friendship friendship = friendService.updateFriend(dto);
        notifyUser(friendship.getUserId(), 3);
        notifyUser(friendship.getFriendId(), 3);
        return ApiResponse.success(FriendshipDTO.fromFriendship(friendship), "Successfully updated friend");
    }

    /**
     * 删除好友
     */
    @DeleteMapping("/{friendId}")
    public ApiResponse<Void> deleteFriend(@PathVariable String friendId,
                                          @RequestHeader("Authorization") String token) {
        String userId = authService.validateToken(token);

        friendService.deleteFriend(userId, friendId);
        notifyUser(userId, 3);
        notifyUser(friendId, 3);
        return ApiResponse.success(null, "Successfully deleted friend");
    }

    /**
     * 拉黑用户
     */
    @PostMapping("/block/{targetId}")
    public ApiResponse<FriendshipDTO> blockUser(@PathVariable String targetId,
                                                @RequestHeader("Authorization") String token) {
        String userId = authService.validateToken(token);

        Friendship friendship = friendService.blockUser(userId, targetId);
        notifyUser(userId, 3);
        notifyUser(targetId, 3);
        return ApiResponse.success(FriendshipDTO.fromFriendship(friendship), "Successfully blocked user");
    }

    /**
     * 取消拉黑
     */
    @PostMapping("/unblock/{targetId}")
    public ApiResponse<Void> unblockUser(@PathVariable String targetId,
                                         @RequestHeader("Authorization") String token) {
        String userId = authService.validateToken(token);

        friendService.unblockUser(userId, targetId);
        notifyUser(userId, 3);
        notifyUser(targetId, 3);
        return ApiResponse.success(null, "Successfully unblocked user");
    }

    /**
     * 搜索好友
     */
    @GetMapping("/search")
    public ApiResponse<List<FriendshipDTO>> searchFriends(@RequestParam String keyword,
                                                          @RequestHeader("Authorization") String token) {
        String userId = authService.validateToken(token);

        List<Friendship> friends = friendService.searchFriends(userId, keyword);
        List<FriendshipDTO> dtos = friends.stream()
                .map(FriendshipDTO::fromFriendship)
                .collect(Collectors.toList());
        return ApiResponse.success(dtos);
    }

    /**
     * 检查是否为好友
     */
    @GetMapping("/is-friend")
    public ApiResponse<Boolean> isFriend(@RequestParam String userId,
                                         @RequestParam String friendId,
                                         @RequestHeader("Authorization") String token) {
        String currentUserId = authService.validateToken(token);

        if (!currentUserId.equals(userId)) {
            throw AuthenticationException.permissionDenied("Cannot check other user's friendships");
        }

        boolean isFriend = friendService.isFriend(userId, friendId);
        return ApiResponse.success(isFriend);
    }

    private void notifyUser(String userId, int code) {
        try {
            wsHandler.sendCodeToUser(userId, code);
        } catch (IOException ignored) {
        }
    }
}
